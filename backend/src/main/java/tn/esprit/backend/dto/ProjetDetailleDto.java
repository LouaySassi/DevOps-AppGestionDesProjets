package tn.esprit.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

/**
 * Request body for creating/updating a ProjetDetaille.
 * Keeps the JPA entity out of the HTTP layer (Sonar rule java:S4684).
 * The projet link is set through /assign-projet, as before (it was @JsonIgnore on the entity).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjetDetailleDto(Long id, String description, String technologie,
                                Double coutProvisoire, LocalDate dateDebut) {

    public ProjetDetaille toEntity() {
        ProjetDetaille projetDetaille = new ProjetDetaille();
        projetDetaille.setId(id);
        projetDetaille.setDescription(description);
        projetDetaille.setTechnologie(technologie);
        projetDetaille.setCoutProvisoire(coutProvisoire);
        projetDetaille.setDateDebut(dateDebut);
        return projetDetaille;
    }
}
