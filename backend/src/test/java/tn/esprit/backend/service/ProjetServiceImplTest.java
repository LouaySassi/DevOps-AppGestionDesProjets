package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl service;

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    @Test
    void addProjet_savesAndReturnsEntity() {
        Projet p = projet(null, "DevOps");
        when(projetRepository.save(p)).thenReturn(projet(1L, "DevOps"));

        assertThat(service.addProjet(p).getId()).isEqualTo(1L);
    }

    @Test
    void updateProjet_savesEntity() {
        Projet p = projet(1L, "DevOps v2");
        when(projetRepository.save(p)).thenReturn(p);

        assertThat(service.updateProjet(p).getSujet()).isEqualTo("DevOps v2");
    }

    @Test
    void deleteProjet_deletesById() {
        service.deleteProjet(3L);

        verify(projetRepository).deleteById(3L);
    }

    @Test
    void getProjetById_returnsEntityWhenFound() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet(1L, "DevOps")));

        assertThat(service.getProjetById(1L).getSujet()).isEqualTo("DevOps");
    }

    @Test
    void getProjetById_returnsNullWhenMissing() {
        when(projetRepository.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.getProjetById(9L)).isNull();
    }

    @Test
    void getAllProjets_returnsRepositoryContent() {
        when(projetRepository.findAll()).thenReturn(List.of(projet(1L, "A")));

        assertThat(service.getAllProjets()).hasSize(1);
    }
}
