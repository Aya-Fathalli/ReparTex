package com.repartex.repository;

import com.repartex.model.DemandeReparation;
import com.repartex.model.Statut;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès à la table demande_reparation (méthodes CRUD fournies par Spring Data). */
public interface DemandeReparationRepository extends JpaRepository<DemandeReparation, Long> {

    List<DemandeReparation> findByStatutOrderByDateDepotDesc(Statut statut);

    List<DemandeReparation> findAllByOrderByDateDepotDesc();
}
