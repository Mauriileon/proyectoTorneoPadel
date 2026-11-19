package com.example.torneo;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "torneo_patrocinador")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class TorneoPatrocinador {
    @EmbeddedId
    private TorneoPatrocinadorId id = new TorneoPatrocinadorId();

    // @MapsId copia el id del torneo/patrocinador dentro de la clave compuesta
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("torneoId")
    @JoinColumn(name = "torneo_id")
    private Torneo torneo;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("patrocinadorId")
    @JoinColumn(name = "patrocinador_id")
    private Patrocinador patrocinador;

    private LocalDate fechaInicioPatrocinio;
    private LocalDate fechaFinPatrocinio;
}
