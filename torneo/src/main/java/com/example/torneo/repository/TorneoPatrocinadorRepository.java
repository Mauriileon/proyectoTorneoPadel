package com.example.torneo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.torneo.TorneoPatrocinador;
import com.example.torneo.TorneoPatrocinadorId;

// Gestiona la entidad intermedia usando su clave primaria compuesta.
public interface TorneoPatrocinadorRepository
        extends JpaRepository<TorneoPatrocinador, TorneoPatrocinadorId> {

    // Cuenta las asociaciones para impedir borrar un torneo que aún tenga patrocinios.
    long countByTorneo_Id(Long torneoId);
}
