package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EquipeController.class)
class EquipeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IEquipeService equipeService;

    private Equipe equipe(Long id, String nom) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite("Backend");
        return e;
    }

    @Test
    void add_withEntrepriseReference_mapsTheEntrepriseId() throws Exception {
        when(equipeService.addEquipe(any(Equipe.class))).thenReturn(equipe(1L, "Alpha"));

        mockMvc.perform(post("/equipe/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Alpha\",\"specialite\":\"Backend\",\"entreprise\":{\"id\":2,\"nom\":\"Esprit\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).addEquipe(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Alpha");
        assertThat(captor.getValue().getEntreprise().getId()).isEqualTo(2L);
    }

    @Test
    void update_withoutEntreprise_leavesItNull() throws Exception {
        when(equipeService.updateEquipe(any(Equipe.class))).thenReturn(equipe(1L, "Alpha v2"));

        mockMvc.perform(put("/equipe/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"nom\":\"Alpha v2\",\"specialite\":\"Backend\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alpha v2"));

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeService).updateEquipe(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
        assertThat(captor.getValue().getEntreprise()).isNull();
    }

    @Test
    void delete_callsService() throws Exception {
        mockMvc.perform(delete("/equipe/delete/1")).andExpect(status().isOk());

        verify(equipeService).deleteEquipe(1L);
    }

    @Test
    void getById_returnsEntity() throws Exception {
        when(equipeService.getEquipeById(1L)).thenReturn(equipe(1L, "Alpha"));

        mockMvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alpha"));
    }

    @Test
    void getAll_returnsList() throws Exception {
        when(equipeService.getAllEquipes()).thenReturn(List.of(equipe(1L, "A"), equipe(2L, "B")));

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getByEntreprise_returnsList() throws Exception {
        when(equipeService.getEquipesByEntreprise(2L)).thenReturn(List.of(equipe(1L, "A")));

        mockMvc.perform(get("/equipe/by-entreprise/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void assignEntreprise_callsService() throws Exception {
        when(equipeService.assignEquipeToEntreprise(1L, 2L)).thenReturn(equipe(1L, "Alpha"));

        mockMvc.perform(put("/equipe/assign-entreprise/1/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void assignProjet_callsService() throws Exception {
        when(equipeService.assignEquipeToProjet(1L, 3L)).thenReturn(equipe(1L, "Alpha"));

        mockMvc.perform(put("/equipe/assign-projet/1/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}
