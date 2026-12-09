package tn.esprit.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;

/**
 * Request body for creating/updating an Equipe.
 * Keeps the JPA entity out of the HTTP layer (Sonar rule java:S4684).
 * The client may reference its entreprise by id, as before: {"entreprise": {"id": 1}}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EquipeDto(Long id, String nom, String specialite, EntrepriseRef entreprise) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntrepriseRef(Long id) {
    }

    public Equipe toEntity() {
        Equipe equipe = new Equipe();
        equipe.setId(id);
        equipe.setNom(nom);
        equipe.setSpecialite(specialite);
        if (entreprise != null && entreprise.id() != null) {
            Entreprise ref = new Entreprise();
            ref.setId(entreprise.id());
            equipe.setEntreprise(ref);
        }
        return equipe;
    }
}
