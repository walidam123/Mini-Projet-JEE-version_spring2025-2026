package com.projet.tp_3.gestionmagasinspring.config;



import com.projet.tp_3.gestionmagasinspring.model.Article;
import com.projet.tp_3.gestionmagasinspring.model.Utilisateur;
import com.projet.tp_3.gestionmagasinspring.repository.ArticleRepository;
import com.projet.tp_3.gestionmagasinspring.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UtilisateurRepository utilisateurRepository;
    private final ArticleRepository articleRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // Créer admin
            if (!utilisateurRepository.existsByUsername("admin")) {
                utilisateurRepository.save(Utilisateur.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Utilisateur.Role.ADMIN)
                        .build());
            }

            // Créer user
            if (!utilisateurRepository.existsByUsername("client1")) {
                utilisateurRepository.save(Utilisateur.builder()
                        .username("client1")
                        .password(passwordEncoder.encode("pass123"))
                        .role(Utilisateur.Role.USER)
                        .build());
            }

            // Créer articles
            if (articleRepository.count() == 0) {
                articleRepository.save(Article.builder()
                        .description("Ordinateur Portable Dell")
                        .prix(new BigDecimal("899.99"))
                        .dateExpiration(LocalDate.of(2026, 12, 31))
                        .quantiteStock(15)
                        .build());

                articleRepository.save(Article.builder()
                        .description("Souris sans fil Logitech")
                        .prix(new BigDecimal("29.99"))
                        .quantiteStock(50)
                        .build());

                articleRepository.save(Article.builder()
                        .description("Clavier mécanique RGB")
                        .prix(new BigDecimal("79.50"))
                        .quantiteStock(30)
                        .build());
            }
        };
    }
}
