package com.example.torneo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad de una pista, asociada obligatoriamente a una sede.
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Pista {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    private Integer aforo;
    private String tipo;
    private Boolean cubierta = false;
    private LocalDate fechaConstruccion;

    // Esta entidad guarda la clave foránea que apunta a Sede.
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    // Una pista puede utilizarse en varios partidos.
    @ToString.Exclude
    @OneToMany(mappedBy = "pista")
    private List<Partido> partidos = new ArrayList<>();

    public void addPartido(Partido partido) {
        partido.setPista(this);
        partidos.add(partido);
    }
}
