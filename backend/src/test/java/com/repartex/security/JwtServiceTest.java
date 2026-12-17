package com.repartex.security;

import com.repartex.model.Role;
import com.repartex.model.Utilisateur;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import javax.crypto.SecretKey;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Vérifie qu'un jeton généré peut être relu, et qu'un jeton signé avec une autre clé est rejeté. */
class JwtServiceTest {

    private final SecurityConfig config = new SecurityConfig();

    @Test
    void jetonGenere_contientLeRoleEtLIdentifiant() {
        SecretKey cle = config.cleJwt("une-cle-de-test-suffisamment-longue-123456");
        JwtService service = new JwtService(config.jwtEncoder(cle), 8);
        Utilisateur u = new Utilisateur("Sarra", "sarra@example.com", "x", Role.CLIENT);
        u.setId(3L);

        Jwt jwt = config.jwtDecoder(cle).decode(service.genererToken(u));

        assertThat(jwt.getSubject()).isEqualTo("3");
        assertThat(jwt.getClaimAsString("role")).isEqualTo("CLIENT");
        assertThat(jwt.getClaimAsString("email")).isEqualTo("sarra@example.com");
    }

    @Test
    void jetonSigneAvecUneAutreCle_estRejete() {
        SecretKey cle1 = config.cleJwt("premiere-cle-de-test-suffisamment-longue");
        SecretKey cle2 = config.cleJwt("seconde-cle-de-test-suffisamment-longue!");
        Utilisateur u = new Utilisateur("Pirate", "p@example.com", "x", Role.ADMIN);
        u.setId(99L);
        String jeton = new JwtService(config.jwtEncoder(cle1), 8).genererToken(u);

        JwtDecoder autreDecodeur = config.jwtDecoder(cle2);
        assertThatThrownBy(() -> autreDecodeur.decode(jeton)).isInstanceOf(JwtException.class);
    }
}
