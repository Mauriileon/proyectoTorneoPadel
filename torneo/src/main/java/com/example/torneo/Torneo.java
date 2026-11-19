package com.example.torneo;

import java.math.BigDecimal;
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
public class Torneo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria = Categoria.P1;

    private Integer temporada;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    @Column(precision = 12, scale = 2)
    private BigDecimal premioTotal;

    private Integer puntosCampeon;

    // N:M con Sede. Torneo es el lado propietario: define la tabla torneo_sede
    @ToString.Exclude
    @ManyToMany
    @JoinTable(name = "torneo_sede",
            joinColumns = @JoinColumn(name = "torneo_id"),
            inverseJoinColumns = @JoinColumn(name = "sede_id"))
    private List<Sede> sedes = new ArrayList<>();

    // 1:N con Partido
    @ToString.Exclude
    @OneToMany(mappedBy = "torneo")
    private List<Partido> partidos = new ArrayList<>();

    // N:M con Patrocinador, a través de la entidad TorneoPatrocinador
    // porque la tabla intermedia tiene campos propios (fechas)
    @ToString.Exclude
    @OneToMany(mappedBy = "torneo")
    private List<TorneoPatrocinador> patrocinios = new ArrayList<>();

    public void addSede(Sede sede) {
        sedes.add(sede);
        sede.getTorneos().add(this);
    }

    public void addPartido(Partido partido) {
        partido.setTorneo(this);
        partidos.add(partido);
    }
}
