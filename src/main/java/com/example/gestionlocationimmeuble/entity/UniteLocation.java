package com.example.gestionlocationimmeuble.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UniteLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numero;

    private int nombrePieces;

    private double surface;

    private double loyer;

    @Enumerated(EnumType.STRING)
    private Statut statut = Statut.DISPONIBLE;
    public enum Statut { DISPONIBLE, OCCUPE }

    @ManyToOne
    @JoinColumn(name = "immeuble_id")
    private Immeuble immeuble;
}
