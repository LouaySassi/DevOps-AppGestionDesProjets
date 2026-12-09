package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl service;

    private Entreprise entreprise(Long id, String nom) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        e.setAdresse("Tunis");
        return e;
    }

    @Test
    void addEntreprise_savesAndReturnsEntity() {
        Entreprise e = entreprise(null, "Esprit");
        when(entrepriseRepository.save(e)).thenReturn(entreprise(1L, "Esprit"));

        Entreprise saved = service.addEntreprise(e);

        assertThat(saved.getId()).isEqualTo(1L);
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_savesEntity() {
        Entreprise e = entreprise(1L, "Esprit v2");
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertThat(service.updateEntreprise(e).getNom()).isEqualTo("Esprit v2");
    }

    @Test
    void deleteEntreprise_deletesById() {
        service.deleteEntreprise(5L);

        verify(entrepriseRepository).deleteById(5L);
    }

    @Test
    void getEntrepriseById_returnsEntityWhenFound() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise(1L, "Esprit")));

        assertThat(service.getEntrepriseById(1L).getNom()).isEqualTo("Esprit");
    }

    @Test
    void getEntrepriseById_returnsNullWhenMissing() {
        when(entrepriseRepository.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.getEntrepriseById(9L)).isNull();
    }

    @Test
    void getAllEntreprises_returnsRepositoryContent() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise(1L, "A"), entreprise(2L, "B")));

        assertThat(service.getAllEntreprises()).hasSize(2);
    }
}
