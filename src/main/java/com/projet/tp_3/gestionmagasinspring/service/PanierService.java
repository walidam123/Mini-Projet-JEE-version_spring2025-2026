package com.projet.tp_3.gestionmagasinspring.service;



import com.projet.tp_3.gestionmagasinspring.model.Article;
import com.projet.tp_3.gestionmagasinspring.model.LignePanier;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class PanierService {

    public static final String PANIER_SESSION = "panier";

    @SuppressWarnings("unchecked")
    public Map<Long, LignePanier> getPanier(HttpSession session) {
        Map<Long, LignePanier> panier = (Map<Long, LignePanier>) session.getAttribute(PANIER_SESSION);
        if (panier == null) {
            panier = new HashMap<>();
            session.setAttribute(PANIER_SESSION, panier);
        }
        return panier;
    }

    public void ajouterArticle(HttpSession session, Article article, int quantite) {
        Map<Long, LignePanier> panier = getPanier(session);

        if (panier.containsKey(article.getId())) {
            LignePanier ligne = panier.get(article.getId());
            ligne.setQuantite(ligne.getQuantite() + quantite);
        } else {
            panier.put(article.getId(), new LignePanier(article, quantite));
        }
    }

    public void modifierQuantite(HttpSession session, Long articleId, int quantite) {
        Map<Long, LignePanier> panier = getPanier(session);

        if (quantite <= 0) {
            panier.remove(articleId);
        } else {
            panier.get(articleId).setQuantite(quantite);
        }
    }

    public void supprimerLigne(HttpSession session, Long articleId) {
        getPanier(session).remove(articleId);
    }

    public void viderPanier(HttpSession session) {
        session.removeAttribute(PANIER_SESSION);
    }

    public BigDecimal getTotal(HttpSession session) {
        return getPanier(session).values().stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getNombreArticles(HttpSession session) {
        return getPanier(session).values().stream()
                .mapToInt(LignePanier::getQuantite)
                .sum();
    }
}
