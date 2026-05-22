package com.projet.tp_3.gestionmagasinspring.repository;


import com.projet.tp_3.gestionmagasinspring.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    @Query("SELECT a FROM Article a WHERE " +
            "(:description IS NULL OR a.description LIKE %:description%) AND " +
            "(:prixMin IS NULL OR a.prix >= :prixMin) AND " +
            "(:prixMax IS NULL OR a.prix <= :prixMax) AND " +
            "(:stockMin IS NULL OR a.quantiteStock >= :stockMin)")
    List<Article> search(
            @Param("description") String description,
            @Param("prixMin") BigDecimal prixMin,
            @Param("prixMax") BigDecimal prixMax,
            @Param("stockMin") Integer stockMin
    );
}