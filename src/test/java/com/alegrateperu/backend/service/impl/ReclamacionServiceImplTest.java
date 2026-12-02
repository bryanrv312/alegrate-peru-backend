package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.ReclamacionCreateRequest;
import com.alegrateperu.backend.dto.ReclamacionResponse;
import com.alegrateperu.backend.dto.ReclamacionRespuestaRequest;
import com.alegrateperu.backend.entity.Donacion;
import com.alegrateperu.backend.entity.Reclamacion;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.entity.enums.EstadoReclamo;
import com.alegrateperu.backend.entity.enums.TipoSolicitudReclamo;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.mapper.ReclamacionMapper;
import com.alegrateperu.backend.repository.DonacionRepository;
import com.alegrateperu.backend.repository.ReclamacionRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReclamacionServiceImplTest {

    @Mock
    private ReclamacionRepository reclamacionRepository;

    @Mock
    private DonacionRepository donacionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ReclamacionMapper reclamacionMapper;

    @InjectMocks
    private ReclamacionServiceImpl reclamacionService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void calcularFechaLimiteHabilesSkipsWeekendsExactly() {
        // Martes 2026-12-01 + 15 días hábiles (3 semanas completas sin feriados) -> Martes 2026-12-22
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate limite = ReclamacionServiceImpl.calcularFechaLimiteHabiles(inicio, 15);
        assertEquals(LocalDate.of(2026, 12, 22), limite);
    }

    @Test
    void createThrowsWhenMinorHasNoApoderado() {
        ReclamacionCreateRequest request = ReclamacionCreateRequest.builder()
                .nombres("Luis")
                .apellidos("Pérez")
                .dni("12345678")
                .correo("luis@test.com")
                .telefono("987654321")
                .esMayorEdad(false)
                .nombreApoderado("   ")
                .tipoSolicitud(TipoSolicitudReclamo.RECLAMO)
                .titulo("Cargo duplicado")
                .descripcion("Detalle")
                .pedido("Devolución")
                .aceptaPrivacidad(true)
                .build();

        assertThrows(BusinessException.class, () -> reclamacionService.create(request));
        verify(reclamacionRepository, never()).save(any());
    }

    @Test
    void createGeneratesSequentialCodigoHojaAndAssociatesDonacion() {
        int currentYear = Year.now().getValue();
        String expectedPrefix = "LR-" + currentYear + "-";

        Donacion donacion = Donacion.builder().id(22L).codigoPublico("don-abc-123").build();
        Reclamacion prev = Reclamacion.builder().codigoHoja(expectedPrefix + "000004").build();

        when(donacionRepository.findByCodigoPublico("don-abc-123")).thenReturn(Optional.of(donacion));
        when(reclamacionRepository.findTopByCodigoHojaStartingWithOrderByCodigoHojaDesc(expectedPrefix))
                .thenReturn(Optional.of(prev));
        when(reclamacionRepository.save(any(Reclamacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reclamacionMapper.toResponse(any(Reclamacion.class))).thenAnswer(inv -> {
            Reclamacion r = inv.getArgument(0);
            return ReclamacionResponse.builder()
                    .codigoHoja(r.getCodigoHoja())
                    .donacionId(r.getDonacion() != null ? r.getDonacion().getId() : null)
                    .estado(r.getEstado())
                    .fechaLimiteRespuesta(r.getFechaLimiteRespuesta())
                    .build();
        });

        ReclamacionCreateRequest request = ReclamacionCreateRequest.builder()
                .nombres("Ana")
                .apellidos("Torres")
                .dni("87654321")
                .correo("ana@test.com")
                .telefono("912345678")
                .esMayorEdad(true)
                .tipoSolicitud(TipoSolicitudReclamo.QUEJA)
                .codigoReferencia("don-abc-123")
                .titulo("Demora en constancia")
                .descripcion("No llegó recibo")
                .pedido("Enviar recibo")
                .aceptaPrivacidad(true)
                .build();

        ReclamacionResponse response = reclamacionService.create(request);

        ArgumentCaptor<Reclamacion> captor = ArgumentCaptor.forClass(Reclamacion.class);
        verify(reclamacionRepository).save(captor.capture());

        assertEquals(expectedPrefix + "000005", response.getCodigoHoja());
        assertEquals(22L, response.getDonacionId());
        assertEquals(EstadoReclamo.PENDIENTE, response.getEstado());
        assertNotNull(response.getFechaLimiteRespuesta());
    }

    @Test
    void responderSetsAdminAndFechaRespuesta() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "super@test.com",
                        null,
                        List.of(new SimpleGrantedAuthority("SUPERADMIN"))
                )
        );

        Usuario superadmin = Usuario.builder().id(1L).email("super@test.com").build();
        Reclamacion reclamo = Reclamacion.builder().id(8L).estado(EstadoReclamo.PENDIENTE).build();

        when(reclamacionRepository.findById(8L)).thenReturn(Optional.of(reclamo));
        when(usuarioRepository.findByEmail("super@test.com")).thenReturn(Optional.of(superadmin));
        when(reclamacionRepository.save(reclamo)).thenReturn(reclamo);
        when(reclamacionMapper.toResponse(reclamo)).thenReturn(
                ReclamacionResponse.builder()
                        .id(8L)
                        .estado(EstadoReclamo.RESPONDIDO)
                        .usuarioAtendioId(1L)
                        .respuestaAdmin("Caso resuelto")
                        .build()
        );

        ReclamacionResponse response = reclamacionService.responder(
                8L,
                new ReclamacionRespuestaRequest(EstadoReclamo.RESPONDIDO, "Caso resuelto")
        );

        assertEquals(EstadoReclamo.RESPONDIDO, reclamo.getEstado());
        assertEquals(superadmin, reclamo.getUsuarioAtendio());
        assertNotNull(reclamo.getFechaRespuesta());
        assertEquals("Caso resuelto", response.getRespuestaAdmin());
    }
}
