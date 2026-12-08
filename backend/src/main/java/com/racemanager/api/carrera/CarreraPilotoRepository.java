package com.racemanager.api.carrera;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CarreraPilotoRepository extends JpaRepository<CarreraPiloto, CarreraPiloto.Clave> {
    List<CarreraPiloto> findByCarreraId(Long carreraId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from CarreraPiloto cp where cp.carreraId = :carreraId")
    void eliminarDeCarrera(@Param("carreraId") Long carreraId);
}
