package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl service;

    private Equipe equipe(Long id, String nom) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite("Backend");
        return e;
    }

    @Test
    void addEquipe_savesAndReturnsEntity() {
        Equipe e = equipe(null, "Alpha");
        when(equipeRepository.save(e)).thenReturn(equipe(1L, "Alpha"));

        assertThat(service.addEquipe(e).getId()).isEqualTo(1L);
    }

    @Test
    void updateEquipe_savesEntity() {
        Equipe e = equipe(1L, "Alpha v2");
        when(equipeRepository.save(e)).thenReturn(e);

        assertThat(service.updateEquipe(e).getNom()).isEqualTo("Alpha v2");
    }

    @Test
    void deleteEquipe_deletesById() {
        service.deleteEquipe(4L);

        verify(equipeRepository).deleteById(4L);
    }

    @Test
    void getEquipeById_returnsEntityWhenFound() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe(1L, "Alpha")));

        assertThat(service.getEquipeById(1L).getNom()).isEqualTo("Alpha");
    }

    @Test
    void getEquipeById_returnsNullWhenMissing() {
        when(equipeRepository.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.getEquipeById(9L)).isNull();
    }

    @Test
    void getAllEquipes_returnsRepositoryContent() {
        when(equipeRepository.findAll()).thenReturn(List.of(equipe(1L, "A"), equipe(2L, "B")));

        assertThat(service.getAllEquipes()).hasSize(2);
    }

    @Test
    void getEquipesByEntreprise_delegatesToRepository() {
        when(equipeRepository.findByEntrepriseId(7L)).thenReturn(List.of(equipe(1L, "A")));

        assertThat(service.getEquipesByEntreprise(7L)).hasSize(1);
    }

    @Test
    void assignEquipeToEntreprise_setsEntrepriseAndSaves() {
        Equipe e = equipe(1L, "Alpha");
        Entreprise entreprise = new Entreprise();
        entreprise.setId(2L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = service.assignEquipeToEntreprise(1L, 2L);

        assertThat(result.getEntreprise()).isSameAs(entreprise);
    }

    @Test
    void assignEquipeToProjet_addsProjetAndSaves() {
        Equipe e = equipe(1L, "Alpha");
        Projet projet = new Projet();
        projet.setId(3L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = service.assignEquipeToProjet(1L, 3L);

        assertThat(result.getProjets()).containsExactly(projet);
    }
}
