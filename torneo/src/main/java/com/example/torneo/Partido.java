package com.example.torneo;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad central del encuentro: fecha, resultado y relaciones con sus participantes.
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Partido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    private Ronda ronda;

    private String resultado;
    private Integer duracionMinutos;
    private Integer espectadores;

    // Cada partido puede pertenecer a un torneo y asignarse a una pista y un árbitro.
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "torneo_id")
    private Torneo torneo;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pista_id")
    private Pista pista;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "arbitro_id")
    private Arbitro arbitro;

    // Se guardan las dos parejas participantes y, opcionalmente, la ganadora.
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pareja1_id", nullable = false)
    private Pareja pareja1;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pareja2_id", nullable = false)
    private Pareja pareja2;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pareja_ganadora_id")
    private Pareja parejaGanadora;
}
