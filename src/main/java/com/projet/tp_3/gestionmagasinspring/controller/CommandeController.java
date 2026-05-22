package com.projet.tp_3.gestionmagasinspring.controller;


import com.projet.tp_3.gestionmagasinspring.model.Commande;
import com.projet.tp_3.gestionmagasinspring.model.LignePanier;
import com.projet.tp_3.gestionmagasinspring.model.Utilisateur;
import com.projet.tp_3.gestionmagasinspring.service.CommandeService;
import com.projet.tp_3.gestionmagasinspring.service.PanierService;
import com.projet.tp_3.gestionmagasinspring.service.UtilisateurService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/commandes")
@RequiredArgsConstructor
public class CommandeController {

    private final CommandeService commandeService;
    private final PanierService panierService;
    private final UtilisateurService utilisateurService;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Utilisateur utilisateur = utilisateurService.getCurrentUser(userDetails);
        List<Commande> commandes;
        if (utilisateur.getRole() == Utilisateur.Role.ADMIN) {
            commandes = commandeService.findAll();
        } else {
            commandes = commandeService.findByUtilisateur(utilisateur.getId());
        }
        model.addAttribute("commandes", commandes);
        return "commandes/liste";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Commande commande = commandeService.findById(id);
        model.addAttribute("commande", commande);
        return "commandes/detail";
    }

    @PostMapping("/valider")
    public String valider(@AuthenticationPrincipal UserDetails userDetails,
                          HttpSession session,
                          RedirectAttributes redirectAttrs) {
        Map<Long, LignePanier> panier = panierService.getPanier(session);

        if (panier.isEmpty()) {
            redirectAttrs.addFlashAttribute("erreur", "Votre panier est vide");
            return "redirect:/panier";
        }

        try {
            Utilisateur utilisateur = utilisateurService.getCurrentUser(userDetails);
            Commande commande = commandeService.validerCommande(utilisateur, panier);
            panierService.viderPanier(session);
            redirectAttrs.addFlashAttribute("success", "Commande #" + commande.getId() + " validée avec succès !");
            return "redirect:/commandes";
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/panier";
        }
    }

    @PostMapping("/valider/{id}")
    public String validerOrdre(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            commandeService.validerCommandeExistante(id);
            redirectAttrs.addFlashAttribute("success", "Commande #" + id + " validée avec succès !");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/commandes";
    }

    @PostMapping("/annuler/{id}")
    public String annuler(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            commandeService.annulerCommande(id);
            redirectAttrs.addFlashAttribute("success", "Commande #" + id + " annulée avec succès !");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/commandes";
    }
}