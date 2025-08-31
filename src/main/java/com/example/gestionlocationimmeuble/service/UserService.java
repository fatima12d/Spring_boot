package com.example.gestionlocationimmeuble.service;

import com.example.gestionlocationimmeuble.entity.Users;
import com.example.gestionlocationimmeuble.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class UserService {
    private final UserRepository repo;
    public UserService(UserRepository repo){ this.repo = repo; }
    
    public List<Users> findProprietaires() {
        return repo.findByRole(Users.Role.PROPRIETAIRE);
    }
    public Users getUtilisateurConnecte() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + email));
    }
    

}
