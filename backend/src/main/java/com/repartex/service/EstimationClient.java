package com.repartex.service;

import com.repartex.dto.EstimationResponse;
import com.repartex.model.TypeDegat;
import com.repartex.model.TypeVetement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * Appelle le service Python d'estimation (POST /estimer).
 * Si le service est indisponible, la demande est quand même enregistrée,
 * simplement sans estimation : l'application reste utilisable.
 */
@Component
public class EstimationClient {

    private static final Logger log = LoggerFactory.getLogger(EstimationClient.class);

    private final RestClient restClient;

    public EstimationClient(@Value("${ia.service.url}") String baseUrl) {
        // Client HTTP/1.1 simple, avec délais courts : si le service Python
        // ne répond pas, on n'attend pas indéfiniment.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public Optional<EstimationResponse> estimer(TypeVetement vetement, TypeDegat degat, String description) {
        try {
            EstimationResponse reponse = restClient.post()
                    .uri("/estimer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "typeVetement", vetement.name(),
                            "typeDegat", degat.name(),
                            "description", description == null ? "" : description))
                    .retrieve()
                    .body(EstimationResponse.class);
            return Optional.ofNullable(reponse);
        } catch (Exception e) {
            log.warn("Service d'estimation indisponible : {}", e.getMessage());
            return Optional.empty();
        }
    }
}
