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

    // 1:N con Partido
    @ToString.Exclude
    @OneToMany(mappedBy = "arbitro")
    private List<Partido> partidos = new ArrayList<>();

    public void addPartido(Partido partido) {
        partido.setArbitro(this);
        partidos.add(partido);
    }
}
