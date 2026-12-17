package com.repartex.repository;

import com.repartex.model.Atelier;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès à la table atelier (méthodes CRUD fournies par Spring Data). */
public interface AtelierRepository extends JpaRepository<Atelier, Long> {
}
