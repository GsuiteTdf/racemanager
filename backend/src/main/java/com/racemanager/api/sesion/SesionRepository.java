package com.racemanager.api.sesion;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionRepository extends JpaRepository<Sesion, Long> {
    List<Sesion> findByCarreraIdOrderByOrdenAsc(Long carreraId);
    List<Sesion> findByCarreraIdIn(Collection<Long> carreraIds);
}
