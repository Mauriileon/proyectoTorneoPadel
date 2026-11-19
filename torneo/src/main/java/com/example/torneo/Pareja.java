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
public class Pareja {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 150)
    private String nombre;

    private LocalDate fechaCreacion;
    private Integer puntosConjuntos = 0;
    private Integer victorias = 0;
    private Integer derrotas = 0;

    // N:M con Jugador. Pareja es el lado propietario: define la tabla pareja_jugador
    @ToString.Exclude
    @ManyToMany
    @JoinTable(name = "pareja_jugador",
            joinColumns = @JoinColumn(name = "pareja_id"),
            inverseJoinColumns = @JoinColumn(name = "jugador_id"))
    private List<Jugador> jugadores = new ArrayList<>();

    // 1:1 con Entrenador (la clave foránea está en entrenador.pareja_id)
    @ToString.Exclude
    @OneToOne(mappedBy = "pareja")
    private Entrenador entrenador;

    // 1:N con Partido (Partido tiene tres claves foráneas hacia Pareja)
    @ToString.Exclude
    @OneToMany(mappedBy = "pareja1")
    private List<Partido> partidosComoPareja1 = new ArrayList<>();

    @ToString.Exclude
    @OneToMany(mappedBy = "pareja2")
    private List<Partido> partidosComoPareja2 = new ArrayList<>();

    @ToString.Exclude
    @OneToMany(mappedBy = "parejaGanadora")
    private List<Partido> partidosGanados = new ArrayList<>();

    public void addJugador(Jugador jugador) {
        jugadores.add(jugador);
        jugador.getParejas().add(this);
    }

    public void setEntrenador(Entrenador entrenador) {
        this.entrenador = entrenador;
        if (entrenador != null) {
            entrenador.setPareja(this);
        }
    }
}
