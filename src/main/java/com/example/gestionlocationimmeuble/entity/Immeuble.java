package com.example.gestionlocationimmeuble.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Immeuble {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String adresse;

    private String description;

    private int nombreUnites;

    private String equipements;
    @ManyToOne
    @JoinColumn(name = "proprietaire_id")
    private Users proprietaire;
    @OneToMany(mappedBy = "immeuble", cascade = CascadeType.ALL)
    private List<UniteLocation> uniteLocations=new ArrayList<>();



}
