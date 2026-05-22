package com.projet.tp_3.gestionmagasinspring.controller;

import com.projet.tp_3.gestionmagasinspring.model.Article;
import com.projet.tp_3.gestionmagasinspring.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public String list(
            @RequestParam(required = false) String description,
            @RequestParam(required = false) BigDecimal prixMin,
            @RequestParam(required = false) BigDecimal prixMax,
            @RequestParam(required = false) Integer stockMin,
            Model model) {

        List<Article> articles;
        if (description != null || prixMin != null || prixMax != null || stockMin != null) {
            articles = articleService.search(description, prixMin, prixMax, stockMin);
        } else {
            articles = articleService.findAll();
        }

        model.addAttribute("articles", articles);
        model.addAttribute("critereDescription", description);
        model.addAttribute("criterePrixMin", prixMin);
        model.addAttribute("criterePrixMax", prixMax);
        model.addAttribute("critereStockMin", stockMin);

        return "articles/liste";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("article", new Article());
        model.addAttribute("mode", "create");
        return "articles/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("article", articleService.findById(id));
        model.addAttribute("mode", "edit");
        return "articles/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Article article, RedirectAttributes redirectAttrs) {
        try {
            if (article.getId() == null) {
                articleService.create(article);
            } else {
                articleService.update(article.getId(), article);
            }
            return "redirect:/articles";
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/articles/new";
        }
    }

    /**
     * ✅ SUPPRESSION ADMIN - Avec confirmation AJAX
     */
    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<String> delete(@PathVariable Long id) {
        try {
            articleService.delete(id);
            return ResponseEntity.ok("Article supprimé avec succès");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: Impossible de supprimer l'article car il est lié à des commandes.");
        }
    }

    /**
     * ✅ SUPPRESSION ADMIN - Via Formulaire POST standard
     */
    @PostMapping("/delete/{id}")
    public String deletePost(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            articleService.delete(id);
            redirectAttrs.addFlashAttribute("success", "Article supprimé avec succès !");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("erreur", "Impossible de supprimer l'article car il est lié à des commandes.");
        }
        return "redirect:/articles";
    }
}