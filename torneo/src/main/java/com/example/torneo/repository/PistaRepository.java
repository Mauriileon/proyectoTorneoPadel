package com.example.torneo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.torneo.Pista;

// Repositorio CRUD de pistas, con ID de tipo Long.
public interface PistaRepository extends JpaRepository<Pista, Long> {
}
