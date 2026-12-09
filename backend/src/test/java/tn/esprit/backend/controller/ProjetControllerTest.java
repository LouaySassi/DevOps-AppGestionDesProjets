package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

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

@WebMvcTest(ProjetController.class)
class ProjetControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IProjetService projetService;

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    @Test
    void add_mapsDtoToEntity() throws Exception {
        when(projetService.addProjet(any(Projet.class))).thenReturn(projet(1L, "DevOps"));

        mockMvc.perform(post("/projet/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sujet\":\"DevOps\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        ArgumentCaptor<Projet> captor = ArgumentCaptor.forClass(Projet.class);
        verify(projetService).addProjet(captor.capture());
        assertThat(captor.getValue().getSujet()).isEqualTo("DevOps");
    }

    @Test
    void update_keepsTheId() throws Exception {
        when(projetService.updateProjet(any(Projet.class))).thenReturn(projet(1L, "DevOps v2"));

        mockMvc.perform(put("/projet/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"sujet\":\"DevOps v2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("DevOps v2"));

        ArgumentCaptor<Projet> captor = ArgumentCaptor.forClass(Projet.class);
        verify(projetService).updateProjet(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(1L);
    }

    @Test
    void delete_callsService() throws Exception {
        mockMvc.perform(delete("/projet/delete/2")).andExpect(status().isOk());

        verify(projetService).deleteProjet(2L);
    }

    @Test
    void getById_returnsEntity() throws Exception {
        when(projetService.getProjetById(1L)).thenReturn(projet(1L, "DevOps"));

        mockMvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("DevOps"));
    }

    @Test
    void getAll_returnsList() throws Exception {
        when(projetService.getAllProjets()).thenReturn(List.of(projet(1L, "A")));

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
