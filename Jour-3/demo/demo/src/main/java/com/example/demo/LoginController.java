package com.example.demo;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller pour la gestion de l'authentification
 */
@Controller
public class LoginController {
    
    /**
     * Affiche la page de connexion
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    /**
     * Redirection après connexion réussie
     * Vérifie si l'utilisateur est déjà connecté
     */
    @GetMapping("/")
    public String home() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // Si l'utilisateur est authentifié, rediriger vers /view
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/view";
        }
        
        // Sinon, rediriger vers la page de connexion
        return "redirect:/login";
    }
}