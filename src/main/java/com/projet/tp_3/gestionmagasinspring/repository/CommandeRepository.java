package com.projet.tp_3.gestionmagasinspring.repository;




import com.projet.tp_3.gestionmagasinspring.model.Commande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    List<Commande> findByUtilisateurIdOrderByDateCommandeDesc(Long utilisateurId);

    List<Commande> findAllByOrderByDateCommandeDesc();
}

