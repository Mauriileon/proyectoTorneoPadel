package com.example.torneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.example.torneo.Partido;
import com.example.torneo.Ronda;

// Consultas de partidos: las convenciones del nombre generan consultas automáticamente.
public interface PartidoRepository extends JpaRepository<Partido, Long> {

    List<Partido> findByTorneoIdOrderByFechaHoraAsc(Long torneoId);

    long countByTorneo_Id(Long torneoId);

    List<Partido> findByTorneoIdAndRonda(Long torneoId, Ronda ronda);

    List<Partido> findByResultadoContainingIgnoreCaseAndTorneoId(String resultado, Long torneoId);

    // JPQL personalizado para buscar el texto del resultado dentro de un torneo.
    @Query("select p from Partido p where p.torneo.id = :torneoId and "
            + "lower(coalesce(p.resultado, '')) like lower(concat('%', :texto, '%'))")
    List<Partido> buscarPorTorneoYResultado(@Param("torneoId") Long torneoId,
                                             @Param("texto") String texto);

    @Query("select count(p) from Partido p where p.pareja1.id = :parejaId "
            + "or p.pareja2.id = :parejaId or p.parejaGanadora.id = :parejaId")
    long contarPartidosDePareja(@Param("parejaId") Long parejaId);

    // Operaciones de borrado masivo; @Transactional ejecuta cada una dentro de una transacción.
    @Modifying
    @Transactional
    long deleteByTorneo_IdAndResultadoIsNull(Long torneoId);

    @Modifying
    @Transactional
    long deleteByRondaAndEspectadoresLessThan(Ronda ronda, Integer espectadores);
}
