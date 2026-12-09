package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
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

@WebMvcTest(ProjetDetailleController.class)
class ProjetDetailleControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IProjetDetailleService projetDetailleService;

    private ProjetDetaille detail(Long id, String techno) {
        ProjetDetaille d = new ProjetDetaille();
        d.setId(id);
        d.setTechnologie(techno);
        d.setDescription("desc");
        return d;
    }

    @Test
    void add_mapsAllFieldsIncludingDate() throws Exception {
        when(projetDetailleService.addProjetDetaille(any(ProjetDetaille.class))).thenReturn(detail(1L, "Spring"));

        mockMvc.perform(post("/projet-detaille/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"desc\",\"technologie\":\"Spring\",\"coutProvisoire\":1500.5,"
                                + "\"dateDebut\":\"2026-01-15\",\"projet\":{\"id\":3}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<ProjetDetaille> captor = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(projetDetailleService).addProjetDetaille(captor.capture());
        ProjetDetaille sent = captor.getValue();
        assertThat(sent.getTechnologie()).isEqualTo("Spring");
        assertThat(sent.getCoutProvisoire()).isEqualTo(1500.5);
        assertThat(sent.getDateDebut()).isEqualTo(LocalDate.of(2026, 1, 15));
        assertThat(sent.getProjet()).isNull();
    }

    @Test
    void update_keepsTheId() throws Exception {
        when(projetDetailleService.updateProjetDetaille(any(ProjetDetaille.class))).thenReturn(detail(1L, "Angular"));

        mockMvc.perform(put("/projet-detaille/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"description\":\"desc\",\"technologie\":\"Angular\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Angular"));

        ArgumentCaptor<ProjetDetaille> captor = ArgumentCaptor.forClass(ProjetDetaille.class);
        verify(projetDetailleService).updateProjetDetaille(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    void delete_callsService() throws Exception {
        mockMvc.perform(delete("/projet-detaille/delete/1")).andExpect(status().isOk());

        verify(projetDetailleService).deleteProjetDetaille(1L);
    }

    @Test
    void getById_returnsEntity() throws Exception {
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(detail(1L, "Spring"));

        mockMvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Spring"));
    }

    @Test
    void getAll_returnsList() throws Exception {
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(detail(1L, "A"), detail(2L, "B")));

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getByProjet_returnsList() throws Exception {
        when(projetDetailleService.getProjetDetaillesByProjet(3L)).thenReturn(List.of(detail(1L, "A")));

        mockMvc.perform(get("/projet-detaille/by-projet/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void assignProjet_callsService() throws Exception {
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 3L)).thenReturn(detail(1L, "Spring"));

        mockMvc.perform(put("/projet-detaille/assign-projet/1/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}
