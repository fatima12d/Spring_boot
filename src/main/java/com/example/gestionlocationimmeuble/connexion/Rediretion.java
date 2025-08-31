package com.example.gestionlocationimmeuble.connexion;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Serializable;
import java.util.Collection;

@Component
public class Rediretion implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();

            if (role.equals("ROLE_ADMIN")) {
                response.sendRedirect("/dashboard");
                return;
            } else if (role.equals("ROLE_PROPRIETAIRE")) {
                response.sendRedirect("/immeubles");
                return;
            } else if (role.equals("ROLE_LOCATAIRE")) {
                response.sendRedirect("/offres");
                return;
            }
        }

        response.sendRedirect("/login?error=role");
    }


}
