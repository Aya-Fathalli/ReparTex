package com.repartex.security;

import com.repartex.model.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Fabrique les jetons JWT remis à l'utilisateur après connexion. */
@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final long dureeHeures;

    public JwtService(JwtEncoder encoder, @Value("${jwt.duree-heures:8}") long dureeHeures) {
        this.encoder = encoder;
        this.dureeHeures = dureeHeures;
    }

    public String genererToken(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("repartex")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(dureeHeures, ChronoUnit.HOURS))
                .subject(String.valueOf(utilisateur.getId()))
                .claim("nom", utilisateur.getNom())
                .claim("email", utilisateur.getEmail())
                .claim("role", utilisateur.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
