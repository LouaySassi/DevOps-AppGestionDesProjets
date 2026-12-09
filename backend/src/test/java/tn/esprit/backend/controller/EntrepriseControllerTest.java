package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EntrepriseController.class)
class EntrepriseControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IEntrepriseService entrepriseService;

    private Entreprise entreprise(Long id, String nom) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        e.setAdresse("Tunis");
        return e;
    }

    @Test
    void add_mapsDtoToEntityAndReturnsSavedEntity() throws Exception {
        when(entrepriseService.addEntreprise(any(Entreprise.class))).thenReturn(entreprise(1L, "Esprit"));

        mockMvc.perform(post("/entreprise/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Esprit\",\"adresse\":\"Tunis\",\"unknownField\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"));

        ArgumentCaptor<Entreprise> captor = ArgumentCaptor.forClass(Entreprise.class);
        verify(entrepriseService).addEntreprise(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Esprit");
        assertThat(captor.getValue().getAdresse()).isEqualTo("Tunis");
        assertThat(captor.getValue().getId()).isNull();
    }

    @Test
    void update_keepsTheId() throws Exception {
        when(entrepriseService.updateEntreprise(any(Entreprise.class))).thenReturn(entreprise(1L, "Esprit v2"));

        mockMvc.perform(put("/entreprise/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Esprit v2\",\"adresse\":\"Tunis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit v2"));

        ArgumentCaptor<Entreprise> captor = ArgumentCaptor.forClass(Entreprise.class);
        verify(entrepriseService).updateEntreprise(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    void delete_callsService() throws Exception {
        mockMvc.perform(delete("/entreprise/delete/1")).andExpect(status().isOk());

        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void getById_returnsEntity() throws Exception {
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(entreprise(1L, "Esprit"));

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void getAll_returnsList() throws Exception {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(entreprise(1L, "A"), entreprise(2L, "B")));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void cors_allowsKnownFrontend() throws Exception {
        mockMvc.perform(options("/entreprise/all")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }

    @Test
    void cors_rejectsUnknownOrigin() throws Exception {
        mockMvc.perform(options("/entreprise/all")
                        .header("Origin", "http://evil.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
