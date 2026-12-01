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

    List<Donacion> findTop10ByCausaIdAndEstadoOrderByFechaCreacionDesc(Long causaId, EstadoDonacion estado);

    List<Donacion> findByUsuarioIdOrCorreoDonanteIgnoreCaseOrderByFechaCreacionDesc(Long usuarioId, String correo);

    Optional<Donacion> findByReferenciaPasarela(String referenciaPasarela);

    @Query("SELECT COALESCE(SUM(d.montoEquivalentePen), 0) FROM Donacion d WHERE d.causa.id = :causaId AND d.estado = :estado")
    BigDecimal sumMontoEquivalentePenByCausaIdAndEstado(
            @Param("causaId") Long causaId,
            @Param("estado") EstadoDonacion estado
    );

    long countByCausaIdAndEstado(Long causaId, EstadoDonacion estado);
}
