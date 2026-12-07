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

// Entidad principal: datos del torneo y relaciones con sedes, partidos y patrocinadores.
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

    // Torneo define la tabla intermedia para asociar varias sedes y torneos.
    @ToString.Exclude
    @ManyToMany
    @JoinTable(name = "torneo_sede",
            joinColumns = @JoinColumn(name = "torneo_id"),
            inverseJoinColumns = @JoinColumn(name = "sede_id"))
    private List<Sede> sedes = new ArrayList<>();

    // Partido guarda la clave foránea que identifica a su torneo.
    @ToString.Exclude
    @OneToMany(mappedBy = "torneo")
    private List<Partido> partidos = new ArrayList<>();

    // La entidad intermedia guarda también las fechas de cada patrocinio.
    @ToString.Exclude
    @OneToMany(mappedBy = "torneo")
    private List<TorneoPatrocinador> patrocinios = new ArrayList<>();

    // Mantiene sincronizados los dos lados de la relación con Sede.
    public void addSede(Sede sede) {
        sedes.add(sede);
        sede.getTorneos().add(this);
    }

    // Asigna el torneo al partido y lo añade a la colección del torneo.
    public void addPartido(Partido partido) {
        partido.setTorneo(this);
        partidos.add(partido);
    }
}
