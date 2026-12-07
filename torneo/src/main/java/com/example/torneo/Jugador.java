package com.example.torneo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad con los datos de un jugador y las parejas en las que participa.
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Jugador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    private String apellidos;
    private String nacionalidad;
    private LocalDate fechaNacimiento;
    private String posicion;
    private String manoDominante;
    private Integer alturaCm;
    private Integer posicionRanking;

    // Relación inversa: Pareja es quien define la tabla intermedia jugador-pareja.
    @ToString.Exclude
    @ManyToMany(mappedBy = "jugadores")
    private List<Pareja> parejas = new ArrayList<>();
}
