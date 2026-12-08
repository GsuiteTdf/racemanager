package com.racemanager.api.circuito;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CircuitoRepository extends JpaRepository<Circuito, Long> {
    List<Circuito> findByActivoTrueOrderByNombreAsc();
    boolean existsByNombreIgnoreCase(String nombre);
}
