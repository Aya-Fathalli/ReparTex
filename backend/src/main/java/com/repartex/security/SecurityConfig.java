package com.repartex.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.repartex.exception.GlobalExceptionHandler;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Sécurité de l'API :
 * - connexion par email + mot de passe, qui renvoie un jeton JWT ;
 * - chaque requête envoie ce jeton dans l'en-tête "Authorization: Bearer ..." ;
 * - le rôle (CLIENT, ATELIER, ADMIN) contenu dans le jeton décide des droits.
 */
@Configuration
@EnableMethodSecurity // active @PreAuthorize sur les contrôleurs
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper mapper) throws Exception {
        http
                .csrf(csrf -> csrf.disable())          // API sans cookies : pas besoin de CSRF
                .cors(Customizer.withDefaults())       // utilise CorsConfig
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login", "/api/auth/inscription").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseurRoles()))
                        .authenticationEntryPoint((req, res, e) ->
                                repondre(res, mapper, HttpStatus.UNAUTHORIZED, "Connexion requise"))
                        .accessDeniedHandler((req, res, e) ->
                                repondre(res, mapper, HttpStatus.FORBIDDEN, "Accès refusé pour votre profil")));
        return http.build();
    }

    /** Transforme le claim "role" du jeton en autorité Spring "ROLE_CLIENT", "ROLE_ADMIN"... */
    private JwtAuthenticationConverter convertisseurRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("role");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    /**
     * Clé secrète qui signe les jetons. Lue dans la variable JWT_SECRET (fichier .env).
     * Si elle est absente, une clé aléatoire est générée au démarrage : rien de secret
     * n'est écrit dans le code, mais les utilisateurs devront se reconnecter après un redémarrage.
     */
    @Bean
    SecretKey cleJwt(@Value("${jwt.secret:}") String secret) {
        byte[] octets;
        if (secret == null || secret.length() < 32) {
            octets = new byte[32];
            new SecureRandom().nextBytes(octets);
            log.warn("JWT_SECRET absent ou trop court (32 caractères minimum) : clé aléatoire générée.");
        } else {
            octets = secret.getBytes(StandardCharsets.UTF_8);
        }
        return new SecretKeySpec(octets, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey cle) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(cle));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey cle) {
        return NimbusJwtDecoder.withSecretKey(cle).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /** Hachage des mots de passe : BCrypt (jamais de mot de passe en clair en base). */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private static void repondre(HttpServletResponse res, ObjectMapper mapper, HttpStatus status, String message)
            throws java.io.IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        mapper.writeValue(res.getWriter(), GlobalExceptionHandler.corps(status, message, null));
    }
}
