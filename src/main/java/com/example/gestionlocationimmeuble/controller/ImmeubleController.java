package com.example.gestionlocationimmeuble.controller;

import com.example.gestionlocationimmeuble.entity.Immeuble;
import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.ImmeubleRepository;
import com.example.gestionlocationimmeuble.service.ImmeubleService;
import com.example.gestionlocationimmeuble.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;



@Controller
@RequestMapping("/immeubles")
public class ImmeubleController {

    private final ImmeubleService service;
    private final UserService userService;
    private final ImmeubleRepository repository;

    public ImmeubleController(ImmeubleService service, UserService userService, ImmeubleRepository repository) {
        this.service = service;
        this.userService = userService;
        this.repository = repository;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "5") int size) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        Page<Immeuble> pageImmeubles;

        if (utilisateurConnecte.getRole() == Users.Role.ADMIN) {
            pageImmeubles = service.findAll(page, size);
        } else {
            pageImmeubles = service.getImmeublesByProprietaire(utilisateurConnecte, page, size);
        }

        model.addAttribute("immeubles", pageImmeubles.getContent());
        model.addAttribute("pageImmeubles", pageImmeubles);
        model.addAttribute("fragment", "immeuble/liste");
        model.addAttribute("currentPage", page);
        model.addAttribute("titre", "Liste des Immeubles");
        return "layout";
    }

    @GetMapping("/rechercher")
    public String rechercher(@RequestParam("motCle") String motCle,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "5") int size,
                             Model model) {

        Page<Immeuble> resultats = repository.findByNomContainingIgnoreCase(motCle, PageRequest.of(page, size));

        model.addAttribute("immeubles", resultats.getContent());
        model.addAttribute("pageImmeubles", resultats);
        model.addAttribute("motCle", motCle);
        model.addAttribute("currentPage", page);
        model.addAttribute("titre", "Résultats de la recherche");
       // return "immeuble/liste";
       // return "layout";
        model.addAttribute("fragment", "immeuble/liste");
        return "layout";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Users proprietaire = userService.getUtilisateurConnecte();


        model.addAttribute("immeuble", new Immeuble());
        model.addAttribute("proprietaires", proprietaire);
        return "immeuble/formulaire";
    }

    @PostMapping("/enregistrer")
    public String saveImmeuble(@ModelAttribute Immeuble immeuble) {
        if (immeuble.getId() == null) { // New Immeuble
            Users proprietaire = userService.getUtilisateurConnecte();
            immeuble.setProprietaire(proprietaire);
        } else { // Update
            Immeuble existing = service.findById(immeuble.getId());
            Users utilisateurConnecte = userService.getUtilisateurConnecte();
            if (utilisateurConnecte.getRole() != Users.Role.ADMIN) {
                // If not admin, keep the original owner
                immeuble.setProprietaire(existing.getProprietaire());
            }
        }
        service.save(immeuble);
        return "redirect:/immeubles";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        Immeuble immeuble = service.findById(id);

        if (immeuble == null) {
            return "redirect:/immeubles";
        }

        if (utilisateurConnecte.getRole() != Users.Role.ADMIN && !immeuble.getProprietaire().equals(utilisateurConnecte)) {
            return "redirect:/immeubles?error=access_denied";
        }

        model.addAttribute("immeuble", immeuble);
        if (utilisateurConnecte.getRole() == Users.Role.ADMIN) {
            model.addAttribute("proprietaires", userService.findProprietaires());
        } else {
            model.addAttribute("proprietaires", null);
        }
        return "immeuble/formulaire";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        Immeuble immeuble = service.findById(id);
        if (immeuble == null) {
            return "redirect:/immeubles";
        }
        if (utilisateurConnecte.getRole() == Users.Role.ADMIN || immeuble.getProprietaire().equals(utilisateurConnecte)) {
            service.delete(id);
        } else {
            return "redirect:/immeubles?error=access_denied";
        }
        return "redirect:/immeubles";
    }
}
