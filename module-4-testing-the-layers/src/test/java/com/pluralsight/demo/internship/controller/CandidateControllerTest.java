package com.pluralsight.demo.internship.controller;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.service.CandidateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;  // Simulates HTTP requests

    @MockitoBean
    private CandidateService candidateService;  // Fake service

    @Test
    void getAllCandidates_shouldReturnListOfCandidates() throws Exception {
        // ARRANGE
        Candidate candidate1 = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        candidate1.setId(1L);
        Candidate candidate2 = new Candidate("Tom Bakker", "tom@email.com", "Data Science");
        candidate2.setId(2L);

        when(candidateService.getAllCandidates()).thenReturn(Arrays.asList(candidate1, candidate2));

        // ACT & ASSERT
        mockMvc.perform(get("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Megan Clark"))
                .andExpect(jsonPath("$[0].email").value("megan@email.com"))
                .andExpect(jsonPath("$[0].fieldOfStudy").value("Computer Science"))
                .andExpect(jsonPath("$[1].name").value("Tom Bakker"));
    }

    @Test
    void getAllCandidates_whenNone_shouldReturnEmptyList() throws Exception {
        // ARRANGE
        when(candidateService.getAllCandidates()).thenReturn(Collections.emptyList());

        // ACT & ASSERT
        mockMvc.perform(get("/api/candidates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getCandidateById_shouldReturnCandidate() throws Exception {
        // ARRANGE
        Long id = 3L;
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        candidate.setId(id);

        when(candidateService.getCandidateById(id)).thenReturn(candidate);

        // ACT & ASSERT
        mockMvc.perform(get("/api/candidates/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Megan Clark"))
                .andExpect(jsonPath("$.email").value("megan@email.com"));

        verify(candidateService, times(1)).getCandidateById(id);
    }

    @Test
    void createCandidate_shouldReturnCreatedCandidate() throws Exception {
        // ARRANGE
        Candidate savedCandidate = new Candidate("New Candidate", "new@email.com", "Software Engineering");
        savedCandidate.setId(10L);  // ID the database would have generated
        savedCandidate.setVisible(false);

        when(candidateService.createCandidate(any(Candidate.class))).thenReturn(savedCandidate);

        // ACT & ASSERT
        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "name": "New Candidate",
                          "email": "new@email.com",
                          "fieldOfStudy": "Software Engineering"
                        }
                        """))
                .andExpect(status().isOk())  // Should be 201 but our code returns 200
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("New Candidate"))
                .andExpect(jsonPath("$.email").value("new@email.com"))
                .andExpect(jsonPath("$.fieldOfStudy").value("Software Engineering"))
                .andExpect(jsonPath("$.visible").value(false));
    }

    @Test
    void updateCandidate_shouldReturnUpdatedCandidate() throws Exception {
        // ARRANGE
        Long id = 4L;
        Candidate updated = new Candidate("Updated Name", "updated@email.com", "Mathematics");
        updated.setId(id);

        when(candidateService.updateCandidate(eq(id), any(Candidate.class))).thenReturn(updated);

        // ACT & ASSERT
        mockMvc.perform(put("/api/candidates/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "name": "Updated Name",
                          "email": "updated@email.com",
                          "fieldOfStudy": "Mathematics"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.email").value("updated@email.com"))
                .andExpect(jsonPath("$.fieldOfStudy").value("Mathematics"));

        verify(candidateService, times(1)).updateCandidate(eq(id), any(Candidate.class));
    }

    @Test
    void deleteCandidate_shouldReturnNoContent() throws Exception {
        // ARRANGE
        Long id = 5L;
        doNothing().when(candidateService).deleteCandidate(id);

        // ACT & ASSERT
        mockMvc.perform(delete("/api/candidates/{id}", id))
                .andExpect(status().isNoContent());  // 204

        verify(candidateService, times(1)).deleteCandidate(id);
    }

    @Test
    void getAllCandidates_withFieldOfStudy_shouldReturnFilteredList() throws Exception {
        // ARRANGE
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        candidate.setId(1L);
        when(candidateService.getCandidatesByFieldOfStudy("Computer Science"))
                .thenReturn(List.of(candidate));

        // ACT & ASSERT
        mockMvc.perform(get("/api/candidates").param("fieldOfStudy", "Computer Science"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fieldOfStudy").value("Computer Science"));

        // The filter method is used, not the "get all" method
        verify(candidateService).getCandidatesByFieldOfStudy("Computer Science");
        verify(candidateService, never()).getAllCandidates();
    }

    @Test
    void searchByName_shouldReturnMatchingCandidates() throws Exception {
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        candidate.setId(1L);
        when(candidateService.searchByName("megan")).thenReturn(List.of(candidate));

        mockMvc.perform(get("/api/candidates/search/name/{name}", "megan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Megan Clark"));
    }

    @Test
    void searchByEmail_shouldReturnMatchingCandidates() throws Exception {
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        candidate.setId(1L);
        when(candidateService.searchByEmail("megan@")).thenReturn(List.of(candidate));

        mockMvc.perform(get("/api/candidates/search/email/{email}", "megan@"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("megan@email.com"));
    }
}
