package com.alegrateperu.backend.repository;

import com.alegrateperu.backend.entity.VisitaWeb;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface VisitaWebRepository extends JpaRepository<VisitaWeb, Long> {

    @Query("""
            SELECT v FROM VisitaWeb v
            LEFT JOIN FETCH v.usuario
            WHERE v.fechaCreacion >= :inicio
              AND v.fechaCreacion < :finExclusivo
              AND (:ruta IS NULL OR v.ruta = :ruta)
            ORDER BY v.fechaCreacion DESC
            """)
    List<VisitaWeb> findFilteredWithUsuario(
            @Param("inicio") OffsetDateTime inicio,
            @Param("finExclusivo") OffsetDateTime finExclusivo,
            @Param("ruta") String ruta
    );

    @Query("""
            SELECT COUNT(v) FROM VisitaWeb v
            WHERE v.fechaCreacion >= :inicio
              AND v.fechaCreacion < :finExclusivo
              AND (:ruta IS NULL OR v.ruta = :ruta)
            """)
    long countFiltered(
            @Param("inicio") OffsetDateTime inicio,
            @Param("finExclusivo") OffsetDateTime finExclusivo,
            @Param("ruta") String ruta
    );
}
