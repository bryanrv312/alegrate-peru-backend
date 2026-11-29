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
        if (perfilRepository.count() == 0) {
            Perfil admin = Perfil.builder()
                    .nombre("ADMIN")
                    .descripcion("Administrador del sistema con acceso total")
                    .activo(true)
                    .build();

            Perfil usuario = Perfil.builder()
                    .nombre("USUARIO")
                    .descripcion("Usuario estándar del sistema")
                    .activo(true)
                    .build();

            perfilRepository.saveAll(List.of(admin, usuario));
            log.info("Perfiles iniciales creados: ADMIN y USUARIO");
        }
    }
}
