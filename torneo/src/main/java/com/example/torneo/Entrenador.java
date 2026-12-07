package com.example.torneo;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad del entrenador; la clave foránea única establece la relación 1:1 con Pareja.
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Entrenador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    private String apellidos;
    private String nacionalidad;
    private LocalDate fechaNacimiento;
    private Integer aniosExperiencia;

    @ToString.Exclude
    @OneToOne
    @JoinColumn(name = "pareja_id", unique = true)
    private Pareja pareja;
}
