package com.projet.tp_3.gestionmagasinspring.service;


import com.projet.tp_3.gestionmagasinspring.model.*;
import com.projet.tp_3.gestionmagasinspring.repository.CommandeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ArticleService articleService;

    public Commande validerCommande(Utilisateur utilisateur, Map<Long, LignePanier> panier) {
        if (panier == null || panier.isEmpty()) {
            throw new RuntimeException("Le panier est vide");
        }

        // Vérifier stock
        for (LignePanier lp : panier.values()) {
            Article article = articleService.findById(lp.getArticle().getId());
            if (article.getQuantiteStock() < lp.getQuantite()) {
                throw new RuntimeException("Stock insuffisant pour: " + article.getDescription());
            }
        }

        // Créer commande
        Commande commande = Commande.builder()
                .utilisateur(utilisateur)
                .dateCommande(LocalDateTime.now())
                .statut(Commande.Statut.VALIDEE)
                .build();

        // Ajouter lignes
        for (LignePanier lp : panier.values()) {
            Article article = articleService.findById(lp.getArticle().getId());

            LigneCommande ligne = LigneCommande.builder()
                    .article(article)
                    .quantite(lp.getQuantite())
                    .prixUnitaire(article.getPrix())
                    .build();

            commande.getLignes().add(ligne);

            // Décrémenter stock
            article.setQuantiteStock(article.getQuantiteStock() - lp.getQuantite());
            articleService.create(article);
        }

        return commandeRepository.save(commande);
    }

    public List<Commande> findByUtilisateur(Long utilisateurId) {
        return commandeRepository.findByUtilisateurIdOrderByDateCommandeDesc(utilisateurId);
    }

    public List<Commande> findAll() {
        return commandeRepository.findAllByOrderByDateCommandeDesc();
    }

    public Commande findById(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
    }

    public void annulerCommande(Long id) {
        Commande commande = findById(id);
        // Si la commande était VALIDEE, on restaure le stock
        if (commande.getStatut() == Commande.Statut.VALIDEE) {
            for (LigneCommande lc : commande.getLignes()) {
                Article article = lc.getArticle();
                article.setQuantiteStock(article.getQuantiteStock() + lc.getQuantite());
                articleService.create(article);
            }
        }
        commande.setStatut(Commande.Statut.ANNULEE);
        commandeRepository.save(commande);
    }

    public void validerCommandeExistante(Long id) {
        Commande commande = findById(id);
        if (commande.getStatut() == Commande.Statut.VALIDEE) {
            return;
        }

        // Vérifier stock
        for (LigneCommande lc : commande.getLignes()) {
            Article article = lc.getArticle();
            if (article.getQuantiteStock() < lc.getQuantite()) {
                throw new RuntimeException("Stock insuffisant pour l'article: " + article.getDescription());
            }
        }

        // Décrémenter stock
        for (LigneCommande lc : commande.getLignes()) {
            Article article = lc.getArticle();
            article.setQuantiteStock(article.getQuantiteStock() - lc.getQuantite());
            articleService.create(article);
        }

        commande.setStatut(Commande.Statut.VALIDEE);
        commandeRepository.save(commande);
    }
}