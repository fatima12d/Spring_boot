package com.example.gestionlocationimmeuble.controller;

import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.UserRepository;
import com.example.gestionlocationimmeuble.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    public UserController(UserRepository userRepo, PasswordEncoder passwordEncoder, UserService userService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
    }

    @GetMapping
    public String listUsers(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "5") int size,
                            Model model) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        if (utilisateurConnecte.getRole() != Users.Role.ADMIN) {
            return "redirect:/?error=access_denied";
        }

        Page<Users> usersPage = userRepo.findAll(PageRequest.of(page, size));
        model.addAttribute("usersPage", usersPage);
        model.addAttribute("fragment", "user/liste");
        model.addAttribute("titre", "Liste des utilisateurs");
        model.addAttribute("currentPage", page);
        return "layout";
    }

    @GetMapping("/new")
    public String newUserForm(Model model) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        if (utilisateurConnecte.getRole() != Users.Role.ADMIN) {
            return "redirect:/?error=access_denied";
        }
        model.addAttribute("user", new Users());
        return "user/formulaire";
    }

    @PostMapping("/save")
    public String saveUser(@ModelAttribute("user") Users user, RedirectAttributes redirectAttributes) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        if (utilisateurConnecte.getRole() != Users.Role.ADMIN) {
            return "redirect:/?error=access_denied";
        }

        if (user.getId() == null || (user.getPassword() != null && !user.getPassword().isEmpty())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            userRepo.findById(user.getId()).ifPresent(existingUser -> user.setPassword(existingUser.getPassword()));
        }

        userRepo.save(user);
        redirectAttributes.addFlashAttribute("success", "Utilisateur enregistré avec succès !");
        return "redirect:/users";
    }

    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        if (utilisateurConnecte.getRole() != Users.Role.ADMIN) {
            return "redirect:/?error=access_denied";
        }

        Users user = userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid user Id:" + id));
        user.setPassword("");
        model.addAttribute("user", user);
        return "user/formulaire";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Users utilisateurConnecte = userService.getUtilisateurConnecte();
        if (utilisateurConnecte.getRole() != Users.Role.ADMIN) {
            return "redirect:/?error=access_denied";
        }
        if (utilisateurConnecte.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("error", "Vous ne pouvez pas supprimer votre propre compte administrateur.");
            return "redirect:/users";
        }

        userRepo.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé avec succès.");
        return "redirect:/users";
    }
}