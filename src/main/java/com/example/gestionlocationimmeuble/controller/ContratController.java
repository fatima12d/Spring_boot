package com.example.gestionlocationimmeuble.controller;


import com.example.gestionlocationimmeuble.entity.Contrat;
import com.example.gestionlocationimmeuble.entity.UniteLocation;
import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.UserRepository;
import com.example.gestionlocationimmeuble.service.ContratService;
import com.example.gestionlocationimmeuble.service.UniteLocationService;
import com.example.gestionlocationimmeuble.service.UserService;
import org.springframework.data.domain.Page;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/contrats")
public class ContratController {

    private final ContratService contratService;
    private final UniteLocationService uniteService;
    private final UserService userService;

    public ContratController(ContratService contratService, UniteLocationService uniteService, UserService userService) {
        this.contratService = contratService;
        this.uniteService = uniteService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "5") int size,
                       Model model) {

        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        Page<Contrat> pageContrats;

        if (utilisateurConnecte.getRole() == Users.Role.PROPRIETAIRE || utilisateurConnecte.getRole() == Users.Role.ADMIN) {
            pageContrats = contratService.findAll(page, size);
            model.addAttribute("titre", "Liste des contrats");
        } else {
            pageContrats = contratService.findByLocataire(utilisateurConnecte, page, size);
            model.addAttribute("titre", "Mes contrats");
        }

        model.addAttribute("contrats", pageContrats.getContent());
        model.addAttribute("pageContrats", pageContrats);
        model.addAttribute("currentPage", page);
        model.addAttribute("fragment", "contrat/liste");

        return "layout";
    }

    @GetMapping("/new")
    public String form(@RequestParam Long uniteId, Model model) {
        UniteLocation unite = uniteService.findById(uniteId);
        if (unite == null || unite.getImmeuble() == null) {
            model.addAttribute("error", "Unité ou immeuble introuvable.");
            return "redirect:/unites"; // ou une page d’erreur
        }

        Contrat contrat = new Contrat();
        contrat.setUniteLocation(unite);
        contrat.setMontant(unite.getLoyer());

        model.addAttribute("contrat", contrat);
        return "contrat/formulaire";
    }

    @PostMapping("/enregistrer")
    public String create(@ModelAttribute Contrat contrat, Model model) {
        try {
            Users locataire = userService.getUtilisateurConnecte();
            contrat.setLocataire(locataire);

            // Sécuriser l’unité existante
            Long uniteId = contrat.getUniteLocation().getId();
            UniteLocation uniteExistante = uniteService.findById(uniteId);
            if (uniteExistante == null || uniteExistante.getImmeuble() == null) {
                throw new IllegalArgumentException("Unité ou immeuble introuvable.");
            }

            contrat.setUniteLocation(uniteExistante);
            contratService.creerContrat(contrat);

            return "redirect:/contrats";
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la création du contrat : " + e.getMessage());
            model.addAttribute("contrat", contrat);
            return "contrat/formulaire";
        }
    }
}
