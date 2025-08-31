package com.example.gestionlocationimmeuble.controller;

import com.example.gestionlocationimmeuble.entity.Immeuble;
import com.example.gestionlocationimmeuble.entity.UniteLocation;
import com.example.gestionlocationimmeuble.entity.Users;

import com.example.gestionlocationimmeuble.service.ImmeubleService;
import com.example.gestionlocationimmeuble.service.UniteLocationService;
import com.example.gestionlocationimmeuble.service.UserService;
import org.springframework.data.domain.Page;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/unites")
public class UniteController {
    private final UniteLocationService service;
    private final ImmeubleService immeubleService;
    private final UserService userService;

    public UniteController(UniteLocationService service, ImmeubleService immeubleService, UserService userService) {
        this.service = service;
        this.immeubleService = immeubleService;
        this.userService = userService;
    }



@GetMapping
public String list(Model model,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "5") int size) {
    Users utilisateurConnecte = userService.getUtilisateurConnecte();
    Page<UniteLocation> pageUnites;
    if (utilisateurConnecte.getRole() == Users.Role.ADMIN) {
        pageUnites = service.findAll(page, size);
    } else {
        pageUnites = service.findByProprietaire(utilisateurConnecte, page, size);
    }
    model.addAttribute("unites", pageUnites.getContent());
    model.addAttribute("pageUnites", pageUnites);
    model.addAttribute("currentPage", page);
    model.addAttribute("fragment", "unitelocation/liste");
    model.addAttribute("titre", "Liste des Unités");
    return "layout";
}


    @GetMapping("/immeuble/{id}")
    public String listByImmeuble(@PathVariable Long id,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "5") int size,
                                 Model model) {
        Immeuble immeuble = immeubleService.findById(id);
        Page<UniteLocation> pageUnites = service.findByImmeuble(immeuble, page, size);
        model.addAttribute("unites", pageUnites.getContent());
        model.addAttribute("pageUnites", pageUnites);
        model.addAttribute("immeuble", immeuble);
        model.addAttribute("fragment", "unitelocation/liste");
        model.addAttribute("titre", "Unités pour l'immeuble " + immeuble.getNom());
        return "layout";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Users proprietaire = userService.getUtilisateurConnecte();
        List<Immeuble> immeublesDuProprietaire = immeubleService.findByProprietaire(proprietaire);
        model.addAttribute("uniteLocation", new UniteLocation());
        model.addAttribute("immeubles", immeubleService.getImmeublesByProprietaire(proprietaire,0, 100).getContent());
        model.addAttribute("proprietaires", userService.findProprietaires());
        return "unitelocation/formulaire";



    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute UniteLocation uniteLocation, RedirectAttributes redirect) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        Immeuble immeuble = immeubleService.findById(uniteLocation.getImmeuble().getId());

        if (immeuble == null) {
            redirect.addFlashAttribute("error", "Immeuble non trouvé.");
            return "redirect:/unites";
        }

        // --- Security Check ---
        if (utilisateurConnecte.getRole() != Users.Role.ADMIN) {
            if (!immeuble.getProprietaire().equals(utilisateurConnecte)) {
                redirect.addFlashAttribute("error", "Vous ne pouvez gérer des unités que dans vos propres immeubles.");
                return "redirect:/unites";
            }
            if (uniteLocation.getId() != null) {
                UniteLocation existingUnite = service.findById(uniteLocation.getId());
                if (existingUnite != null && !existingUnite.getImmeuble().getProprietaire().equals(utilisateurConnecte)) {
                     redirect.addFlashAttribute("error", "Vous n'êtes pas autorisé à modifier cette unité.");
                     return "redirect:/unites";
                }
            }
        }

        // --- Save Logic ---
        if (uniteLocation.getId() == null) { // New unit
            uniteLocation.setStatut(UniteLocation.Statut.DISPONIBLE);
        } else { // Existing unit
            UniteLocation existingUnite = service.findById(uniteLocation.getId());
            if (uniteLocation.getStatut() == null) {
                uniteLocation.setStatut(existingUnite.getStatut());
            }
        }

        service.save(uniteLocation);
        return "redirect:/unites";
    }


    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        UniteLocation unite = service.findById(id);

        if (unite == null || unite.getImmeuble() == null) {
            return "redirect:/unites";
        }

        if (utilisateurConnecte.getRole() != Users.Role.ADMIN && !unite.getImmeuble().getProprietaire().equals(utilisateurConnecte)) {
            return "redirect:/unites?error=access_denied";
        }

        model.addAttribute("uniteLocation", unite);
        if (utilisateurConnecte.getRole() == Users.Role.ADMIN) {
            model.addAttribute("immeubles", immeubleService.findAll());
        } else {
            model.addAttribute("immeubles", immeubleService.findByProprietaire(utilisateurConnecte));
        }
        return "unitelocation/formulaire";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        UniteLocation unite = service.findById(id);

        if (unite == null || unite.getImmeuble() == null) {
            return "redirect:/unites";
        }

        if (utilisateurConnecte.getRole() == Users.Role.ADMIN || unite.getImmeuble().getProprietaire().equals(utilisateurConnecte)) {
            service.delete(id);
        } else {
            return "redirect:/unites?error=access_denied";
        }
        return "redirect:/unites";
    }

    @GetMapping("/rechercher")
    public String search(@RequestParam("motCle") String motCle,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "5") int size,
                         Model model) {
        Page<UniteLocation> resultats = service.searchByNumero(motCle, page, size);
        model.addAttribute("unites", resultats.getContent());
        model.addAttribute("pageUnites", resultats);
        model.addAttribute("motCle", motCle);
        model.addAttribute("fragment", "unitelocation/liste");
        model.addAttribute("titre", "Résultats de la recherche");
        return "layout";
    }
}
