package com.example.torneo;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class TorneoPatrocinadorId implements Serializable {
    @Column(name = "torneo_id")
    private Long torneoId;

    @Column(name = "patrocinador_id")
    private Long patrocinadorId;
}
