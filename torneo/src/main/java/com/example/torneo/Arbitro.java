package com.example.torneo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad con los datos del árbitro y los partidos que tiene asignados.
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Arbitro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    private String apellidos;
    private String nacionalidad;
    private LocalDate fechaNacimiento;
    private Integer aniosExperiencia;

    // Un árbitro puede dirigir varios partidos; Partido contiene la clave foránea.
    @ToString.Exclude
    @OneToMany(mappedBy = "arbitro")
    private List<Partido> partidos = new ArrayList<>();

    // Mantiene sincronizados los dos lados de la relación.
    public void addPartido(Partido partido) {
        partido.setArbitro(this);
        partidos.add(partido);
    }
}
