package com.example.gestionlocationimmeuble.controller;

import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login(){
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new Users());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute Users user) {
        if (userRepo.findByEmail(user.getEmail()).isPresent()) {
            return "redirect:/register?error=email_exists";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Users.Role.LOCATAIRE);
        userRepo.save(user);
        return "redirect:/login?registered";
    }
}
