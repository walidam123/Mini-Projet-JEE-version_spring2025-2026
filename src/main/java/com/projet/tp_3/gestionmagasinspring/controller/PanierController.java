package com.projet.tp_3.gestionmagasinspring.controller;


import com.projet.tp_3.gestionmagasinspring.model.Article;
import com.projet.tp_3.gestionmagasinspring.model.LignePanier;
import com.projet.tp_3.gestionmagasinspring.service.ArticleService;
import com.projet.tp_3.gestionmagasinspring.service.PanierService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;



import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/panier")
@RequiredArgsConstructor
public class PanierController {

    private final ArticleService articleService;
    private final PanierService panierService;

    @GetMapping
    public String view(HttpSession session, Model model) {
        var panier = panierService.getPanier(session);

        BigDecimal total = panier.values().stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("panierItems", panier.values());
        model.addAttribute("total", total);
        model.addAttribute("nbArticles", panierService.getNombreArticles(session));

        return "panier";
    }

    @PostMapping("/ajouter")
    public String add(@RequestParam Long articleId, @RequestParam int quantite, HttpSession session) {
        Article article = articleService.findById(articleId);
        panierService.ajouterArticle(session, article, quantite);
        return "redirect:/articles";
    }

    @PostMapping("/modifier")
    public String update(@RequestParam Long articleId, @RequestParam int quantite, HttpSession session) {
        panierService.modifierQuantite(session, articleId, quantite);
        return "redirect:/panier";
    }

    @PostMapping("/supprimer")
    public String delete(@RequestParam Long articleId, HttpSession session) {
        panierService.supprimerLigne(session, articleId);
        return "redirect:/panier";
    }
}