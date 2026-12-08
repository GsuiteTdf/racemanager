package com.racemanager.api.piloto;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PilotoRepository extends JpaRepository<Piloto, Long> {

    @Query("select p from Piloto p, Equipo e where e.id = p.equipoId and e.ligaId = :ligaId order by p.nickname")
    List<Piloto> findByLigaId(@Param("ligaId") Long ligaId);

    @Query("select p from Piloto p, Equipo e where e.id = p.equipoId and e.ligaId = :ligaId and p.id = :id")
    Optional<Piloto> findByIdAndLigaId(@Param("id") Long id, @Param("ligaId") Long ligaId);

    @Query("select p from Piloto p, Equipo e where e.id = p.equipoId and e.ligaId = :ligaId and p.id in :ids")
    List<Piloto> findByIdInAndLigaId(@Param("ids") Collection<Long> ids, @Param("ligaId") Long ligaId);

    boolean existsByEquipoIdAndNicknameIgnoreCase(Long equipoId, String nickname);

    List<Piloto> findByIdIn(Collection<Long> ids);
}
