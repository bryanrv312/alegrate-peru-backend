package com.alegrateperu.backend.config;

import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.repository.PerfilRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PerfilRepository perfilRepository;

    @Override
    public void run(String... args) {
        List<Perfil> perfilesBase = List.of(
                Perfil.builder()
                        .nombre("ADMIN")
                        .descripcion("Administrador del sistema con acceso operativo y de configuración")
                        .activo(true)
                        .build(),
                Perfil.builder()
                        .nombre("USUARIO")
                        .descripcion("Usuario estándar del sistema")
                        .activo(true)
                        .build(),
                Perfil.builder()
                        .nombre("SUPERADMIN")
                        .descripcion("Superadministrador con control total del sistema y gestión de administradores")
                        .activo(true)
                        .build()
        );

        perfilesBase.forEach(this::ensurePerfilExists);
    }

    private void ensurePerfilExists(Perfil perfil) {
        if (!perfilRepository.existsByNombre(perfil.getNombre())) {
            perfilRepository.save(perfil);
            log.info("Perfil inicial creado: {}", perfil.getNombre());
        }
    }
}
