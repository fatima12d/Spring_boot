package com.example.gestionlocationimmeuble.controller;

import com.example.gestionlocationimmeuble.entity.Paiement;
import com.example.gestionlocationimmeuble.repository.PaimentRepository;
import com.example.gestionlocationimmeuble.service.ContratService;
import com.example.gestionlocationimmeuble.service.ImmeubleService;
import com.example.gestionlocationimmeuble.service.UniteLocationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class DashboardController {
    private final ImmeubleService immeubleService;
    private final UniteLocationService uniteService;
    private final ContratService contratService;
    private final PaimentRepository paimentRepository;

    public DashboardController(ImmeubleService immeubleService, UniteLocationService uniteService, ContratService contratService, PaimentRepository paimentRepository) {
        this.immeubleService = immeubleService;
        this.uniteService = uniteService;
        this.contratService = contratService;
        this.paimentRepository = paimentRepository;
    }

    @GetMapping({"/","/dashboard"})
    public String dashboard(Model m){
        m.addAttribute("totalImmeubles", immeubleService.findAll().size());
        m.addAttribute("totalUnites", uniteService.findAll().size());
        m.addAttribute("unitesDisponibles", uniteService.findByStatut(com.example.gestionlocationimmeuble.entity.UniteLocation.Statut.DISPONIBLE).size());
        m.addAttribute("unitesOccupees", uniteService.findByStatut(com.example.gestionlocationimmeuble.entity.UniteLocation.Statut.OCCUPE).size());
        m.addAttribute("contratsActifs", contratService.findActifs().size());
        m.addAttribute("listeImmeubles", immeubleService.findAll());
        m.addAttribute("listeUnites", uniteService.findAll());

        // --- Statistiques de reporting ---
        List<Paiement> allPayments = paimentRepository.findAll();

        double totalRevenue = allPayments.stream()
                .filter(p -> p.getStatut() == Paiement.StatutPaiement.PAYE)
                .mapToDouble(Paiement::getMontant)
                .sum();

        long unpaidRentsCount = allPayments.stream()
                .filter(p -> (p.getStatut() == Paiement.StatutPaiement.EN_ATTENTE || p.getStatut() == Paiement.StatutPaiement.EN_RETARD)
                        && p.getDateEcheance().isBefore(LocalDate.now()))
                .count();

        m.addAttribute("totalRevenue", totalRevenue);
        m.addAttribute("unpaidRentsCount", unpaidRentsCount);
        // --- Fin des statistiques ---

        m.addAttribute("fragment", "dashboard");
        m.addAttribute("titre", "Tableau de bord");
        return "layout";
    }
}