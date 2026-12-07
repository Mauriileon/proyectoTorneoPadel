package com.example.torneo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad con los datos del patrocinador y sus patrocinios de torneos.
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Patrocinador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    private String sector;
    private String pais;
    private String web;

    @Column(precision = 12, scale = 2)
    private BigDecimal importeAnual;

    // Relación inversa; TorneoPatrocinador conserva además las fechas del patrocinio.
    @ToString.Exclude
    @OneToMany(mappedBy = "patrocinador")
    private List<TorneoPatrocinador> patrocinios = new ArrayList<>();
}
