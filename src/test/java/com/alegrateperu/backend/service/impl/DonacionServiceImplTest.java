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
import com.alegrateperu.backend.entity.enums.MetodoPagoVisible;
import com.alegrateperu.backend.entity.enums.MonedaCodigo;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.mapper.DonacionMapper;
import com.alegrateperu.backend.repository.CausaRepository;
import com.alegrateperu.backend.repository.DonacionRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonacionServiceImplTest {

    @Mock
    private DonacionRepository donacionRepository;

    @Mock
    private CausaRepository causaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private DonacionMapper donacionMapper;

    @InjectMocks
    private DonacionServiceImpl donacionService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createRejectsAdminAndSuperadminWithForbidden() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@test.com",
                        null,
                        List.of(new SimpleGrantedAuthority("ADMIN"))
                )
        );

        DonacionCreateRequest request = DonacionCreateRequest.builder()
                .causaId(1L)
                .nombreDonante("Admin")
                .correoDonante("admin@test.com")
                .moneda(MonedaCodigo.PEN)
                .montoBruto(new BigDecimal("50.00"))
                .metodoPagoVisible(MetodoPagoVisible.YAPE_PLIN)
                .build();

        BusinessException adminEx = assertThrows(BusinessException.class, () -> donacionService.create(request));
        assertEquals(HttpStatus.FORBIDDEN, adminEx.getStatus());

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "super@test.com",
                        null,
                        List.of(new SimpleGrantedAuthority("SUPERADMIN"))
                )
        );
        BusinessException superEx = assertThrows(BusinessException.class, () -> donacionService.create(request));
        assertEquals(HttpStatus.FORBIDDEN, superEx.getStatus());

        verify(donacionRepository, never()).save(any());
    }

    @Test
    void createCalculatesUsdToPenAndAssociatesUsuario() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "bryan@test.com",
                        null,
                        List.of(new SimpleGrantedAuthority("USUARIO"))
                )
        );

        Usuario usuario = Usuario.builder().id(7L).email("bryan@test.com").build();
        Causa causa = Causa.builder().id(1L).estado(EstadoCausa.ACTIVA).build();

        when(usuarioRepository.findByEmail("bryan@test.com")).thenReturn(Optional.of(usuario));
        when(causaRepository.findById(1L)).thenReturn(Optional.of(causa));
        when(donacionRepository.save(any(Donacion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(donacionMapper.toResponse(any(Donacion.class)))
                .thenAnswer(inv -> {
                    Donacion d = inv.getArgument(0);
                    return DonacionResponse.builder()
                            .codigoPublico(d.getCodigoPublico())
                            .montoEquivalentePen(d.getMontoEquivalentePen())
                            .tipoCambio(d.getTipoCambio())
                            .estado(d.getEstado())
                            .build();
                });

        DonacionCreateRequest request = DonacionCreateRequest.builder()
                .causaId(1L)
                .nombreDonante("Bryan")
                .correoDonante("bryan@test.com")
                .telefonoDonante("987654321")
                .moneda(MonedaCodigo.USD)
                .montoBruto(new BigDecimal("10.00"))
                .metodoPagoVisible(MetodoPagoVisible.TARJETA_EXTRANJERA)
                .build();

        DonacionResponse response = donacionService.create(request);

        ArgumentCaptor<Donacion> captor = ArgumentCaptor.forClass(Donacion.class);
        verify(donacionRepository).save(captor.capture());

        assertEquals(usuario, captor.getValue().getUsuario());
        assertEquals(new BigDecimal("3.7000"), response.getTipoCambio());
        assertEquals(new BigDecimal("37.00"), response.getMontoEquivalentePen());
        assertEquals(EstadoDonacion.PENDIENTE, response.getEstado());
        assertNotNull(response.getCodigoPublico());
    }

    @Test
    void getPublicRecientesMasksAnonymousDonors() {
        Donacion anon = Donacion.builder()
                .codigoPublico("uuid-1")
                .nombreDonante("Juan Perez")
                .esAnonimo(true)
                .estado(EstadoDonacion.COMPLETADA)
                .build();

        when(causaRepository.existsById(1L)).thenReturn(true);
        when(donacionRepository.findTop20ByCausaIdAndEstadoOrderByPagadoEnDescFechaCreacionDesc(1L, EstadoDonacion.COMPLETADA))
                .thenReturn(List.of(anon));
        when(donacionMapper.toPublicResponseList(List.of(anon))).thenReturn(List.of(
                DonacionPublicResponse.builder().codigoPublico("uuid-1").nombreDonante("Donante anónimo").esAnonimo(true).build()
        ));

        List<DonacionPublicResponse> result = donacionService.getPublicRecientesByCausa(1L);

        assertEquals(1, result.size());
        assertEquals("Donante anónimo", result.get(0).getNombreDonante());
    }

    @Test
    void updateEstadoTransitionsPendienteToCompletada() {
        Donacion pending = Donacion.builder().id(11L).estado(EstadoDonacion.PENDIENTE).build();
        when(donacionRepository.findById(11L)).thenReturn(Optional.of(pending));
        when(donacionRepository.save(pending)).thenReturn(pending);
        when(donacionMapper.toResponse(pending)).thenReturn(
                DonacionResponse.builder().id(11L).estado(EstadoDonacion.COMPLETADA).build()
        );

        DonacionResponse response = donacionService.updateEstado(11L, new DonacionEstadoRequest(EstadoDonacion.COMPLETADA));

        assertEquals(EstadoDonacion.COMPLETADA, pending.getEstado());
        assertNotNull(pending.getPagadoEn());
        assertEquals(EstadoDonacion.COMPLETADA, response.getEstado());
    }
}
