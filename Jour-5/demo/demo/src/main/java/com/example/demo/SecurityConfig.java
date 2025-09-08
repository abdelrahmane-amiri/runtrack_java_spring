package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration de Spring Security avec authentification basique
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    /**
     * Configuration des règles de sécurité
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Configuration des autorisations
            .authorizeHttpRequests(authz -> authz
                // Pages publiques (accessibles sans authentification)
                .requestMatchers("/", "/h2-console/**").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**").permitAll() // Ressources statiques
                
                // Pages d'administration (rôle ADMIN requis)
                .requestMatchers("/debug/**").hasRole("ADMIN")
                
                // Toutes les autres pages nécessitent une authentification
                .anyRequest().authenticated()
            )
            
            // Configuration du formulaire de connexion
            .formLogin(form -> form
                .loginPage("/login")           // Page de connexion personnalisée
                .permitAll()                   // Page de connexion accessible à tous
                .defaultSuccessUrl("/view", true) // Redirection après connexion réussie
                .failureUrl("/login?error=true") // Redirection en cas d'erreur
            )
            
            // Configuration de la déconnexion
            .logout(logout -> logout
                .logoutUrl("/logout")          // URL pour se déconnecter
                .logoutSuccessUrl("/login?logout=true") // Redirection après déconnexion
                .permitAll()                   // Déconnexion accessible à tous
                .invalidateHttpSession(true)  // Invalider la session
                .clearAuthentication(true)    // Effacer l'authentification
            )
            
            // Désactiver CSRF pour H2 Console (développement seulement)
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/h2-console/**")
            )
            
            // Permettre l'affichage de H2 Console dans une iframe
            .headers(headers -> headers
                .frameOptions().sameOrigin()
            );
            
        return http.build();
    }
    
    /**
     * Configuration des utilisateurs en mémoire
     */
    @Bean
    public UserDetailsService userDetailsService() {
        // Utilisateur normal
        UserDetails user = User.builder()
            .username("user")
            .password(passwordEncoder().encode("password"))
            .roles("USER")
            .build();
            
        // Utilisateur administrateur
        UserDetails admin = User.builder()
            .username("admin")
            .password(passwordEncoder().encode("admin123"))
            .roles("USER", "ADMIN")
            .build();
            
        // Utilisateur de démonstration
        UserDetails demo = User.builder()
            .username("demo")
            .password(passwordEncoder().encode("demo"))
            .roles("USER")
            .build();
            
        return new InMemoryUserDetailsManager(user, admin, demo);
    }
    
    /**
     * Encodeur de mot de passe
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}