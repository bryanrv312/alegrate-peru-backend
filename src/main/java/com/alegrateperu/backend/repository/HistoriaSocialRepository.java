package com.alegrateperu.backend.repository;

import com.alegrateperu.backend.entity.HistoriaSocial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriaSocialRepository extends JpaRepository<HistoriaSocial, Long> {

    List<HistoriaSocial> findByCausaIdAndActivoTrueOrderByOrdenAsc(Long causaId);

    List<HistoriaSocial> findByCausaIdOrderByOrdenAsc(Long causaId);
}
