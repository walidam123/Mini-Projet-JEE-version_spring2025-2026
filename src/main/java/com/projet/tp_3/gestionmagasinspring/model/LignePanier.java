package com.projet.tp_3.gestionmagasinspring.model;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * BEAN : LignePanier
 * RÔLE : Représente une ligne temporaire dans le panier (non persistée en BDD)
 * STOCKAGE : Session HTTP jusqu'à validation de la commande
 *
 * Différence avec LigneCommande :
 * - LignePanier : temporaire, en session, pas d'ID
 * - LigneCommande : persistée en BDD, a un ID, liée à une Commande
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LignePanier {

    private Article article;
    private int quantite;

    /**
     * Calcule le sous-total de cette ligne (prix × quantité)
     * @return BigDecimal sous-total
     */
    public BigDecimal getSousTotal() {
        return article.getPrix().multiply(BigDecimal.valueOf(quantite));
    }
}