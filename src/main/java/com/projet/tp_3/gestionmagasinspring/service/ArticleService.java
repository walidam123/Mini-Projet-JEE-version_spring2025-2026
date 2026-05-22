package com.projet.tp_3.gestionmagasinspring.service;



import com.projet.tp_3.gestionmagasinspring.model.Article;
import com.projet.tp_3.gestionmagasinspring.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ArticleService {

    private final ArticleRepository articleRepository;

    public Article create(Article article) {
        return articleRepository.save(article);
    }

    public Article update(Long id, Article article) {
        Article existing = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        existing.setDescription(article.getDescription());
        existing.setPrix(article.getPrix());
        existing.setDateExpiration(article.getDateExpiration());
        existing.setQuantiteStock(article.getQuantiteStock());
        return articleRepository.save(existing);
    }

    public void delete(Long id) {
        articleRepository.deleteById(id);
    }

    public Article findById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
    }

    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    public List<Article> search(String description, BigDecimal prixMin, BigDecimal prixMax, Integer stockMin) {
        return articleRepository.search(description, prixMin, prixMax, stockMin);
    }
}