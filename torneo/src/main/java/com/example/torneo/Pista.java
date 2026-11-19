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

    // N:1 con Sede (aquí está la clave foránea sede_id)
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    // 1:N con Partido
    @ToString.Exclude
    @OneToMany(mappedBy = "pista")
    private List<Partido> partidos = new ArrayList<>();

    public void addPartido(Partido partido) {
        partido.setPista(this);
        partidos.add(partido);
    }
}
