package com.alegrateperu.backend.repository;

import com.alegrateperu.backend.entity.Causa;
import com.alegrateperu.backend.entity.enums.EstadoCausa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CausaRepository extends JpaRepository<Causa, Long> {

    Optional<Causa> findFirstByEstado(EstadoCausa estado);

    List<Causa> findByEstadoInOrderByFinalizaEnDesc(List<EstadoCausa> estados);

    boolean existsByEstado(EstadoCausa estado);

    Optional<Causa> findBySlug(String slug);
}
