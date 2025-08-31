package com.example.gestionlocationimmeuble.repository;

import com.example.gestionlocationimmeuble.entity.Contrat;
import com.example.gestionlocationimmeuble.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaimentRepository extends JpaRepository<Paiement,Long> {
    List<Paiement> findByContrat(Contrat contrat);
    List<Paiement> findByContratAndStatut(Contrat contrat, Paiement.StatutPaiement statut);

}
