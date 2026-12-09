package tn.esprit.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tn.esprit.backend.entity.Projet;

/**
 * Request body for creating/updating a Projet.
 * Keeps the JPA entity out of the HTTP layer (Sonar rule java:S4684).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjetDto(Long id, String sujet) {

    public Projet toEntity() {
        Projet projet = new Projet();
        projet.setId(id);
        projet.setSujet(sujet);
        return projet;
    }
}
