package com.alegrateperu.backend.repository;

import com.alegrateperu.backend.entity.Donacion;
import com.alegrateperu.backend.entity.enums.EstadoDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DonacionRepository extends JpaRepository<Donacion, Long> {

    Optional<Donacion> findByCodigoPublico(String codigoPublico);

    List<Donacion> findTop20ByCausaIdAndEstadoOrderByPagadoEnDescFechaCreacionDesc(Long causaId, EstadoDonacion estado);

    List<Donacion> findByUsuarioIdOrCorreoDonanteIgnoreCaseOrderByFechaCreacionDesc(Long usuarioId, String correo);

    Optional<Donacion> findByReferenciaPasarela(String referenciaPasarela);

    @Query("SELECT COALESCE(SUM(d.montoEquivalentePen), 0) FROM Donacion d WHERE d.causa.id = :causaId AND d.estado = :estado")
    BigDecimal sumMontoEquivalentePenByCausaIdAndEstado(
            @Param("causaId") Long causaId,
            @Param("estado") EstadoDonacion estado
    );

    long countByCausaIdAndEstado(Long causaId, EstadoDonacion estado);

    boolean existsByCausaId(Long causaId);

    @Query("""
            SELECT d FROM Donacion d
            LEFT JOIN FETCH d.causa c
            LEFT JOIN FETCH d.usuario u
            WHERE (:usuarioId IS NULL OR u.id = :usuarioId)
              AND (:causaId IS NULL OR c.id = :causaId)
              AND (:estado IS NULL OR d.estado = :estado)
            ORDER BY d.fechaCreacion DESC
            """)
    List<Donacion> findAllFiltered(
            @Param("usuarioId") Long usuarioId,
            @Param("causaId") Long causaId,
            @Param("estado") EstadoDonacion estado
    );
}
