package com.example.torneo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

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

    // N:M con Pareja (el lado propietario es Pareja)
    @ToString.Exclude
    @ManyToMany(mappedBy = "jugadores")
    private List<Pareja> parejas = new ArrayList<>();
}
