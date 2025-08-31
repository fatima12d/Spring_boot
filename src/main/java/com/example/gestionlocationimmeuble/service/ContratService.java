package com.example.gestionlocationimmeuble.service;

import com.example.gestionlocationimmeuble.entity.Contrat;
import com.example.gestionlocationimmeuble.entity.Paiement;
import com.example.gestionlocationimmeuble.entity.UniteLocation;
import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.ContratRepository;
import com.example.gestionlocationimmeuble.repository.PaimentRepository;
import com.example.gestionlocationimmeuble.repository.UniteLocRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContratService {

    private final ContratRepository repository;
    private final UniteLocRepository uniteLocRepository;
    private final PaimentRepository paimentRepository;

    public ContratService(ContratRepository repository, UniteLocRepository uniteLocRepository, PaimentRepository paimentRepository) {
        this.repository = repository;
        this.uniteLocRepository = uniteLocRepository;
        this.paimentRepository = paimentRepository;
    }

    public Page<Contrat> findAll(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    

    public Contrat get(Long id) {
        return repository.findByIdWithDetails(id).orElse(null);
    }

    @Transactional
    public Contrat creerContrat(Contrat c) {
        if (c.getMontant() == null || c.getDateDebut() == null || c.getDateFin() == null || c.getUniteLocation() == null || c.getUniteLocation().getId() == null) {
            throw new IllegalArgumentException("Le contrat est incomplet : montant, dates ou unité manquants.");
        }
        if (c.getDateFin().isBefore(c.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début.");
        }

        UniteLocation unite = uniteLocRepository.findById(c.getUniteLocation().getId())
                .orElseThrow(() -> new IllegalArgumentException("Unité de location introuvable."));

        // Marquer l’unité comme occupée
        unite.setStatut(UniteLocation.Statut.OCCUPE);
        uniteLocRepository.save(unite);

        c.setUniteLocation(unite);

        // Sauvegarder le contrat
        Contrat saved = repository.save(c);

        // Générer les paiements mensuels pour la durée du contrat
        java.time.LocalDate datePaiement = saved.getDateDebut();
        while (!datePaiement.isAfter(saved.getDateFin())) {
            Paiement p = Paiement.builder()
                    .contrat(saved)
                    .montant(saved.getMontant())
                    .dateEcheance(datePaiement)
                    .statut(Paiement.StatutPaiement.EN_ATTENTE)
                    .build();
            paimentRepository.save(p);
            datePaiement = datePaiement.plusMonths(1);
        }

        return saved;
    }
    public Page<Contrat> findByLocataire(Users locataire, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findByLocataire(locataire, pageable);
    }

    public List<Contrat> findActifs() {
        return repository.findActifs();
    }

}
