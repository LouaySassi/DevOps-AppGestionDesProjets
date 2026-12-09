package tn.esprit.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tn.esprit.backend.entity.Entreprise;

/**
 * Request body for creating/updating an Entreprise.
 * Keeps the JPA entity out of the HTTP layer (Sonar rule java:S4684).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EntrepriseDto(Long id, String nom, String adresse) {

    public Entreprise toEntity() {
        Entreprise entreprise = new Entreprise();
        entreprise.setId(id);
        entreprise.setNom(nom);
        entreprise.setAdresse(adresse);
        return entreprise;
    }
}
