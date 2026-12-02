package com.alegrateperu.backend.repository;

import com.alegrateperu.backend.entity.Reclamacion;
import com.alegrateperu.backend.entity.enums.EstadoReclamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReclamacionRepository extends JpaRepository<Reclamacion, Long> {

    Optional<Reclamacion> findByCodigoHoja(String codigoHoja);

    Optional<Reclamacion> findTopByCodigoHojaStartingWithOrderByCodigoHojaDesc(String prefix);

    List<Reclamacion> findByEstadoOrderByFechaCreacionDesc(EstadoReclamo estado);

    List<Reclamacion> findAllByOrderByFechaCreacionDesc();
}
