package com.example.torneo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad que representa el recinto y agrupa sus pistas.
@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Sede {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    private String ciudad;
    private String pais;
    private String direccion;
    private Integer aforo;
    private LocalDate fechaInauguracion;

    // Pista es el lado propietario de esta relación y guarda sede_id.
    @ToString.Exclude
    @OneToMany(mappedBy = "sede")
    private List<Pista> pistas = new ArrayList<>();

    // Relación inversa: Torneo define la tabla intermedia con las sedes.
    @ToString.Exclude
    @ManyToMany(mappedBy = "sedes")
    private List<Torneo> torneos = new ArrayList<>();

    // Asigna la sede al objeto pista y añade la pista a la colección.
    public void addPista(Pista pista) {
        pista.setSede(this);
        pistas.add(pista);
    }
}
