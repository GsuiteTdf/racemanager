package com.racemanager.api.carrera;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CarreraRepository extends JpaRepository<Carrera, Long> {
    List<Carrera> findByLigaIdOrderByFechaHoraAsc(Long ligaId);
    Optional<Carrera> findByIdAndLigaId(Long id, Long ligaId);
    List<Carrera> findByLigaIdAndEstadoOrderByFechaHoraAsc(Long ligaId, Carrera.Estado estado);
    List<Carrera> findByIdIn(Collection<Long> ids);
}
