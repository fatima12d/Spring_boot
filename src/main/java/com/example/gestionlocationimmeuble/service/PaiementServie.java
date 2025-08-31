package com.example.gestionlocationimmeuble.service;

import com.example.gestionlocationimmeuble.entity.Contrat;
import com.example.gestionlocationimmeuble.entity.Paiement;
import com.example.gestionlocationimmeuble.repository.PaimentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PaiementServie {
    private final PaimentRepository repo;

    public PaiementServie(PaimentRepository repo) {
        this.repo = repo;
    }

    public List<Paiement> byContrat(Contrat c){ return repo.findByContrat(c); }
    public Paiement regler(Paiement p){
        p.setDateVersement(LocalDate.now());
        p.setStatut(Paiement.StatutPaiement.PAYE);
        return repo.save(p);
    }

    public Paiement findById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public List<Paiement> byContratAndStatut(Contrat c, Paiement.StatutPaiement statut) {
        return repo.findByContratAndStatut(c, statut);
    }
}
