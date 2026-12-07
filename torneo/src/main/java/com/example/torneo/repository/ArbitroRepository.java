package com.example.torneo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.torneo.Arbitro;

// JpaRepository aporta las operaciones CRUD para Arbitro sin implementarlas a mano.
public interface ArbitroRepository extends JpaRepository<Arbitro, Long> {
}
