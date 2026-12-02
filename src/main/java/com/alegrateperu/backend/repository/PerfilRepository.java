package com.alegrateperu.backend.repository;

import com.alegrateperu.backend.entity.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    Optional<Perfil> findByNombre(String nombre);

    boolean existsByNombre(String nombre);

    List<Perfil> findByNombreNotIgnoreCase(String nombre);
}
