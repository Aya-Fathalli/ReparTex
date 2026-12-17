package com.repartex;

import com.repartex.model.Role;
import com.repartex.security.UtilisateurConnecte;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/** Utilisateurs fictifs réutilisés dans les tests. */
public final class TestUtilisateurs {

    public static final UtilisateurConnecte ADMIN = new UtilisateurConnecte(1L, "Admin", "admin@repartex.tn", Role.ADMIN);
    public static final UtilisateurConnecte ATELIER = new UtilisateurConnecte(2L, "Atelier", "atelier@repartex.tn", Role.ATELIER);
    public static final UtilisateurConnecte SARRA = new UtilisateurConnecte(3L, "Sarra Ben Ali", "sarra@example.com", Role.CLIENT);
    public static final UtilisateurConnecte YOUSSEF = new UtilisateurConnecte(4L, "Youssef", "youssef@example.com", Role.CLIENT);

    private TestUtilisateurs() {
    }

    /** Simule une requête envoyée avec le jeton JWT de cet utilisateur (tests MockMvc). */
    public static JwtRequestPostProcessor jeton(UtilisateurConnecte u) {
        return jwt()
                .jwt(j -> j.subject(String.valueOf(u.id()))
                        .claim("nom", u.nom())
                        .claim("email", u.email())
                        .claim("role", u.role().name()))
                .authorities(new SimpleGrantedAuthority("ROLE_" + u.role().name()));
    }
}
