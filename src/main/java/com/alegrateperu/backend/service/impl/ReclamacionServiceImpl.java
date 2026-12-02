package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.ReclamacionCreateRequest;
import com.alegrateperu.backend.dto.ReclamacionResponse;
import com.alegrateperu.backend.dto.ReclamacionRespuestaRequest;
import com.alegrateperu.backend.entity.Donacion;
import com.alegrateperu.backend.entity.Reclamacion;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.entity.enums.EstadoReclamo;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.mapper.ReclamacionMapper;
import com.alegrateperu.backend.repository.DonacionRepository;
import com.alegrateperu.backend.repository.ReclamacionRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.security.SecurityUtils;
import com.alegrateperu.backend.service.ReclamacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReclamacionServiceImpl implements ReclamacionService {

    private static final int PLAZO_DIAS_HABILES = 15;

    private final ReclamacionRepository reclamacionRepository;
    private final DonacionRepository donacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReclamacionMapper reclamacionMapper;

    @Override
    @Transactional
    public ReclamacionResponse create(ReclamacionCreateRequest request) {
        if (!Boolean.TRUE.equals(request.getAceptaPrivacidad())) {
            throw new BusinessException("Debe aceptar la política de privacidad");
        }

        boolean esMayorEdad = request.getEsMayorEdad() == null || request.getEsMayorEdad();
        String nombreApoderado = trimToNull(request.getNombreApoderado());
        if (!esMayorEdad && nombreApoderado == null) {
            throw new BusinessException("El nombre del apoderado es obligatorio cuando el reclamante es menor de edad");
        }

        String codigoReferencia = trimToNull(request.getCodigoReferencia());
        Donacion donacionAsociada = codigoReferencia != null
                ? donacionRepository.findByCodigoPublico(codigoReferencia).orElse(null)
                : null;

        Usuario usuarioAsociado = resolveOptionalAuthenticatedUser();
        BigDecimal montoReclamado = request.getMontoReclamadoPen() != null
                ? request.getMontoReclamadoPen().setScale(2, RoundingMode.HALF_UP)
                : null;

        LocalDate hoy = LocalDate.now();
        Reclamacion reclamacion = Reclamacion.builder()
                .codigoHoja(generateNextCodigoHoja(hoy.getYear()))
                .usuario(usuarioAsociado)
                .donacion(donacionAsociada)
                .nombres(request.getNombres().trim())
                .apellidos(request.getApellidos().trim())
                .dni(request.getDni().trim())
                .correo(request.getCorreo().trim())
                .telefono(request.getTelefono().trim())
                .esMayorEdad(esMayorEdad)
                .nombreApoderado(nombreApoderado)
                .tipoSolicitud(request.getTipoSolicitud())
                .codigoReferencia(codigoReferencia)
                .montoReclamadoPen(montoReclamado)
                .titulo(request.getTitulo().trim())
                .descripcion(request.getDescripcion().trim())
                .pedido(request.getPedido().trim())
                .aceptaPrivacidad(true)
                .estado(EstadoReclamo.PENDIENTE)
                .fechaLimiteRespuesta(calcularFechaLimiteHabiles(hoy, PLAZO_DIAS_HABILES))
                .build();

        return reclamacionMapper.toResponse(reclamacionRepository.save(reclamacion));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReclamacionResponse> findAll(EstadoReclamo estado) {
        List<Reclamacion> lista = estado != null
                ? reclamacionRepository.findByEstadoOrderByFechaCreacionDesc(estado)
                : reclamacionRepository.findAllByOrderByFechaCreacionDesc();
        return reclamacionMapper.toResponseList(lista);
    }

    @Override
    @Transactional
    public ReclamacionResponse responder(Long id, ReclamacionRespuestaRequest request) {
        Reclamacion reclamacion = reclamacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reclamación no encontrada con id: " + id));

        Authentication auth = SecurityUtils.getAuthenticated()
                .orElseThrow(() -> new BusinessException("Usuario no autenticado", HttpStatus.UNAUTHORIZED));

        Usuario adminAtendio = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + auth.getName()));

        reclamacion.setEstado(request.getEstado());
        reclamacion.setRespuestaAdmin(request.getRespuestaAdmin().trim());
        reclamacion.setUsuarioAtendio(adminAtendio);
        reclamacion.setFechaRespuesta(LocalDateTime.now());

        return reclamacionMapper.toResponse(reclamacionRepository.save(reclamacion));
    }

    public static LocalDate calcularFechaLimiteHabiles(LocalDate fechaInicio, int diasHabiles) {
        LocalDate fecha = fechaInicio;
        int agregados = 0;
        while (agregados < diasHabiles) {
            fecha = fecha.plusDays(1);
            DayOfWeek dia = fecha.getDayOfWeek();
            if (dia != DayOfWeek.SATURDAY && dia != DayOfWeek.SUNDAY) {
                agregados++;
            }
        }
        return fecha;
    }

    private String generateNextCodigoHoja(int year) {
        String prefix = "LR-" + year + "-";
        int nextSeq = reclamacionRepository.findTopByCodigoHojaStartingWithOrderByCodigoHojaDesc(prefix)
                .map(Reclamacion::getCodigoHoja)
                .map(code -> code.substring(prefix.length()))
                .map(Integer::parseInt)
                .orElse(0) + 1;
        return String.format("LR-%d-%06d", year > 0 ? year : Year.now().getValue(), nextSeq);
    }

    private Usuario resolveOptionalAuthenticatedUser() {
        Optional<Authentication> maybeAuth = SecurityUtils.getAuthenticated();
        if (maybeAuth.isEmpty()) {
            return null;
        }
        return usuarioRepository.findByEmail(maybeAuth.get().getName()).orElse(null);
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
