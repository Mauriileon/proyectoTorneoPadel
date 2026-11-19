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

    // 1:N con Pista (mappedBy = campo "sede" de Pista)
    @ToString.Exclude
    @OneToMany(mappedBy = "sede")
    private List<Pista> pistas = new ArrayList<>();

    // N:M con Torneo (el lado propietario es Torneo)
    @ToString.Exclude
    @ManyToMany(mappedBy = "sedes")
    private List<Torneo> torneos = new ArrayList<>();

    public void addPista(Pista pista) {
        pista.setSede(this);
        pistas.add(pista);
    }
}
