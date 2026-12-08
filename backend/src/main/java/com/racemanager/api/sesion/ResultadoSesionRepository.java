package com.racemanager.api.sesion;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultadoSesionRepository extends JpaRepository<ResultadoSesion, Long> {
    List<ResultadoSesion> findBySesionIdIn(Collection<Long> sesionIds);
    List<ResultadoSesion> findBySesionIdOrderByPosicionAsc(Long sesionId);
}
