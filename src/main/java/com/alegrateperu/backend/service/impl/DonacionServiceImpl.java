package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.DonacionCreateRequest;
import com.alegrateperu.backend.dto.DonacionEstadoRequest;
import com.alegrateperu.backend.dto.DonacionPublicResponse;
import com.alegrateperu.backend.dto.DonacionResponse;
import com.alegrateperu.backend.entity.Causa;
import com.alegrateperu.backend.entity.Donacion;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.entity.enums.EstadoCausa;
import com.alegrateperu.backend.entity.enums.EstadoDonacion;
import com.alegrateperu.backend.entity.enums.MonedaCodigo;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.mapper.DonacionMapper;
import com.alegrateperu.backend.repository.CausaRepository;
import com.alegrateperu.backend.repository.DonacionRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.security.SecurityUtils;
import com.alegrateperu.backend.service.DonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DonacionServiceImpl implements DonacionService {

    private static final BigDecimal TIPO_CAMBIO_PEN = new BigDecimal("1.0000");
    private static final BigDecimal TIPO_CAMBIO_USD = new BigDecimal("3.7000");

    private final DonacionRepository donacionRepository;
    private final CausaRepository causaRepository;
    private final UsuarioRepository usuarioRepository;
    private final DonacionMapper donacionMapper;

    @Override
    @Transactional
    @CacheEvict(value = {"donacionesPublicas", "causaActiva"}, allEntries = true)
    public DonacionResponse create(DonacionCreateRequest request) {
        Usuario usuarioAsociado = resolveAuthenticatedDonante();

        Causa causa = causaRepository.findById(request.getCausaId())
                .orElseThrow(() -> new ResourceNotFoundException("Causa no encontrada con id: " + request.getCausaId()));

        if (causa.getEstado() != EstadoCausa.ACTIVA) {
            throw new BusinessException("Solo se pueden registrar donaciones para la causa ACTIVA");
        }

        BigDecimal tipoCambio = resolveTipoCambio(request.getMoneda());
        BigDecimal montoBruto = request.getMontoBruto().setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoEquivalentePen = montoBruto.multiply(tipoCambio).setScale(2, RoundingMode.HALF_UP);

        String telefono = (request.getTelefonoDonante() != null && !request.getTelefonoDonante().isBlank())
                ? request.getTelefonoDonante().trim()
                : null;
        String urlComprobante = (request.getUrlComprobante() != null && !request.getUrlComprobante().isBlank())
                ? request.getUrlComprobante().trim()
                : null;

        Donacion donacion = Donacion.builder()
                .codigoPublico(UUID.randomUUID().toString())
                .causa(causa)
                .usuario(usuarioAsociado)
                .nombreDonante(request.getNombreDonante().trim())
                .correoDonante(request.getCorreoDonante().trim())
                .telefonoDonante(telefono)
                .mensaje(request.getMensaje())
                .esAnonimo(Boolean.TRUE.equals(request.getEsAnonimo()))
                .moneda(request.getMoneda())
                .montoBruto(montoBruto)
                .tipoCambio(tipoCambio)
                .montoEquivalentePen(montoEquivalentePen)
                .metodoPagoVisible(request.getMetodoPagoVisible())
                .urlComprobante(urlComprobante)
                .estado(EstadoDonacion.PENDIENTE)
                .build();

        return donacionMapper.toResponse(donacionRepository.save(donacion));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "donacionesPublicas", key = "#causaId")
    public List<DonacionPublicResponse> getPublicRecientesByCausa(Long causaId) {
        if (!causaRepository.existsById(causaId)) {
            throw new ResourceNotFoundException("Causa no encontrada con id: " + causaId);
        }
        return donacionMapper.toPublicResponseList(
                donacionRepository.findTop20ByCausaIdAndEstadoOrderByPagadoEnDescFechaCreacionDesc(causaId, EstadoDonacion.COMPLETADA)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonacionResponse> getMisDonaciones() {
        Authentication auth = SecurityUtils.getAuthenticated()
                .orElseThrow(() -> new BusinessException("Usuario no autenticado", HttpStatus.UNAUTHORIZED));

        Usuario usuario = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + auth.getName()));

        return donacionMapper.toResponseList(
                donacionRepository.findByUsuarioIdOrCorreoDonanteIgnoreCaseOrderByFechaCreacionDesc(
                        usuario.getId(), usuario.getEmail())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonacionResponse> getAdminDonaciones(Long usuarioId, Long causaId, EstadoDonacion estado) {
        return donacionMapper.toResponseList(donacionRepository.findAllFiltered(usuarioId, causaId, estado));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"donacionesPublicas", "causaActiva"}, allEntries = true)
    public DonacionResponse updateEstado(Long id, DonacionEstadoRequest request) {
        EstadoDonacion nuevoEstado = request.getEstado();
        if (nuevoEstado != EstadoDonacion.COMPLETADA && nuevoEstado != EstadoDonacion.FALLIDA) {
            throw new BusinessException("Solo se permite cambiar el estado a COMPLETADA o FALLIDA");
        }

        Donacion donacion = donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donación no encontrada con id: " + id));

        if (donacion.getEstado() != EstadoDonacion.PENDIENTE) {
            throw new BusinessException(
                    "Solo se pueden validar donaciones en estado PENDIENTE",
                    HttpStatus.CONFLICT);
        }

        donacion.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoDonacion.COMPLETADA) {
            donacion.setPagadoEn(LocalDateTime.now());
        }

        return donacionMapper.toResponse(donacionRepository.save(donacion));
    }

    private Usuario resolveAuthenticatedDonante() {
        Optional<Authentication> maybeAuth = SecurityUtils.getAuthenticated();
        if (maybeAuth.isEmpty()) {
            return null;
        }
        Authentication auth = maybeAuth.get();
        if (SecurityUtils.hasAnyAuthority(auth, "ADMIN", "SUPERADMIN")) {
            throw new BusinessException(
                    "Las cuentas administrativas no pueden realizar donaciones",
                    HttpStatus.FORBIDDEN);
        }
        return usuarioRepository.findByEmail(auth.getName()).orElse(null);
    }

    private BigDecimal resolveTipoCambio(MonedaCodigo moneda) {
        return moneda == MonedaCodigo.USD ? TIPO_CAMBIO_USD : TIPO_CAMBIO_PEN;
    }
}
