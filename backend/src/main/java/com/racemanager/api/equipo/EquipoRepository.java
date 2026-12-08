package com.racemanager.api.equipo;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    List<Equipo> findByLigaIdOrderByNombreAsc(Long ligaId);
    Optional<Equipo> findByIdAndLigaId(Long id, Long ligaId);
    boolean existsByLigaIdAndNombreIgnoreCase(Long ligaId, String nombre);
    List<Equipo> findByIdIn(Collection<Long> ids);
}
