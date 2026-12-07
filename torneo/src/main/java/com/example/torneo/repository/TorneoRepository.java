package com.example.torneo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.torneo.Categoria;
import com.example.torneo.Torneo;

// CRUD de torneos y consultas derivadas a partir del nombre de sus métodos.
public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    List<Torneo> findByNombreContainingIgnoreCaseAndCategoria(String nombre, Categoria categoria);

    List<Torneo> findByNombreContainingIgnoreCase(String nombre);

    List<Torneo> findByCategoriaAndTemporada(Categoria categoria, Integer temporada);

    List<Torneo> findAllByOrderByFechaInicioDesc();

    long countByCategoria(Categoria categoria);

    Optional<Torneo> findTopByOrderByPremioTotalDesc();

    // JPQL para filtrar por temporada y exigir un mínimo de puntos.
    @Query("select t from Torneo t where t.temporada = :temporada and t.puntosCampeon >= :puntos")
    List<Torneo> buscarPorTemporadaYPuntos(@Param("temporada") Integer temporada,
                                           @Param("puntos") Integer puntos);
}
