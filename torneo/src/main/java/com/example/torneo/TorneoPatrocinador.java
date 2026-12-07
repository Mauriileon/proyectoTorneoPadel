package com.example.torneo;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// Entidad intermedia para la relación Torneo-Patrocinador, con fechas propias.
@Entity
@Table(name = "torneo_patrocinador")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class TorneoPatrocinador {
    @EmbeddedId
    private TorneoPatrocinadorId id = new TorneoPatrocinadorId();

    // @MapsId reutiliza en la clave compuesta el ID de la entidad relacionada.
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
