package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    private ProjetDetaille detail(Long id, String techno) {
        ProjetDetaille d = new ProjetDetaille();
        d.setId(id);
        d.setTechnologie(techno);
        d.setDescription("desc");
        return d;
    }

    @Test
    void addProjetDetaille_savesAndReturnsEntity() {
        ProjetDetaille d = detail(null, "Spring");
        when(projetDetailleRepository.save(d)).thenReturn(detail(1L, "Spring"));

        assertThat(service.addProjetDetaille(d).getId()).isEqualTo(1L);
    }

    @Test
    void updateProjetDetaille_savesEntity() {
        ProjetDetaille d = detail(1L, "Angular");
        when(projetDetailleRepository.save(d)).thenReturn(d);

        assertThat(service.updateProjetDetaille(d).getTechnologie()).isEqualTo("Angular");
    }

    @Test
    void deleteProjetDetaille_deletesById() {
        service.deleteProjetDetaille(6L);

        verify(projetDetailleRepository).deleteById(6L);
    }

    @Test
    void getProjetDetailleById_returnsEntityWhenFound() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail(1L, "Spring")));

        assertThat(service.getProjetDetailleById(1L).getTechnologie()).isEqualTo("Spring");
    }

    @Test
    void getProjetDetailleById_returnsNullWhenMissing() {
        when(projetDetailleRepository.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.getProjetDetailleById(9L)).isNull();
    }

    @Test
    void getAllProjetsDetailles_returnsRepositoryContent() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail(1L, "A"), detail(2L, "B")));

        assertThat(service.getAllProjetsDetailles()).hasSize(2);
    }

    @Test
    void getProjetDetaillesByProjet_delegatesToRepository() {
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(List.of(detail(1L, "A")));

        assertThat(service.getProjetDetaillesByProjet(3L)).hasSize(1);
    }

    @Test
    void assignProjetDetailleToProjet_setsProjetAndSaves() {
        ProjetDetaille d = detail(1L, "Spring");
        Projet projet = new Projet();
        projet.setId(3L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(d));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjetDetaille result = service.assignProjetDetailleToProjet(1L, 3L);

        assertThat(result.getProjet()).isSameAs(projet);
    }
}
