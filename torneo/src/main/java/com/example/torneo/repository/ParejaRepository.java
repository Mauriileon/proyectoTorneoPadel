package com.example.torneo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.torneo.Pareja;

// Repositorio CRUD de parejas; Spring Data genera la implementación.
public interface ParejaRepository extends JpaRepository<Pareja, Long> {
}
