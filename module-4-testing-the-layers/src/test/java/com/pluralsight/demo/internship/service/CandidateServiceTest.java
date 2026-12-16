package com.pluralsight.demo.internship.service;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.repository.CandidateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CandidateServiceTest {

    @Mock
    private CandidateRepository candidateRepository;

    @InjectMocks
    private CandidateService candidateService;

    // ---------- getAllCandidates ----------

    @Test
    void getAllCandidates_shouldReturnAllCandidates() {
        // ARRANGE
        List<Candidate> candidates = Arrays.asList(
                new Candidate("Megan Clark", "megan@email.com", "Computer Science"),
                new Candidate("Tom Bakker", "tom@email.com", "Data Science"),
                new Candidate("Sara Jansen", "sara@email.com", "Mathematics"));
        when(candidateRepository.findAll()).thenReturn(candidates);

        // ACT
        List<Candidate> result = candidateService.getAllCandidates();

        // ASSERT
        assertEquals(3, result.size());
        verify(candidateRepository, times(1)).findAll();
    }

    @Test
    void getAllCandidates_whenNone_shouldReturnEmptyList() {
        when(candidateRepository.findAll()).thenReturn(Collections.emptyList());

        List<Candidate> result = candidateService.getAllCandidates();

        assertTrue(result.isEmpty());
    }

    // ---------- getCandidateById ----------

    @Test
    void getCandidateById_whenFound_shouldReturnCandidate() {
        // ARRANGE
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        candidate.setId(1L);
        when(candidateRepository.findById(1L)).thenReturn(Optional.of(candidate));

        // ACT
        Candidate result = candidateService.getCandidateById(1L);

        // ASSERT
        assertEquals(1L, result.getId());
        assertEquals("Megan Clark", result.getName());
    }

    @Test
    void getCandidateById_whenNotFound_shouldThrowException() {
        when(candidateRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            candidateService.getCandidateById(99L);
        });
        assertEquals("Candidate not found with id: 99", exception.getMessage());
    }

    // ---------- createCandidate ----------

    @Test
    void createCandidate_shouldSetRegisteredAt() {
        // ARRANGE: return whatever object is passed to save()
        Candidate input = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(inv -> inv.getArgument(0));

        // ACT
        Candidate result = candidateService.createCandidate(input);

        // ASSERT
        assertNotNull(result.getRegisteredAt());
        verify(candidateRepository).save(argThat(candidate ->
                candidate.getRegisteredAt() != null
        ));
    }

    @Test
    void createCandidate_whenVisibleByDefaultTrue_shouldBeVisible() {
        // ARRANGE
        ReflectionTestUtils.setField(candidateService, "visibleByDefault", true);
        Candidate input = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        input.setVisible(false);  // Not visible initially
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(inv -> inv.getArgument(0));

        // ACT
        Candidate result = candidateService.createCandidate(input);

        // ASSERT
        assertTrue(result.isVisible());
        verify(candidateRepository, times(1)).save(argThat(Candidate::isVisible));
    }

    @Test
    void createCandidate_whenVisibleByDefaultFalse_shouldNotBeVisible() {
        // ARRANGE
        ReflectionTestUtils.setField(candidateService, "visibleByDefault", false);
        Candidate input = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        input.setVisible(true);  // Service should override this with the config value
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(inv -> inv.getArgument(0));

        // ACT
        Candidate result = candidateService.createCandidate(input);

        // ASSERT
        assertFalse(result.isVisible());
    }

    // ---------- updateCandidate ----------

    @Test
    void updateCandidate_shouldUpdateFieldsAndSave() {
        // ARRANGE
        Candidate existing = new Candidate("Old Name", "old@email.com", "Old Field");
        existing.setId(1L);
        Candidate changes = new Candidate("New Name", "new@email.com", "New Field");

        when(candidateRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(inv -> inv.getArgument(0));

        // ACT
        Candidate result = candidateService.updateCandidate(1L, changes);

        // ASSERT
        assertEquals(1L, result.getId());
        assertEquals("New Name", result.getName());
        assertEquals("new@email.com", result.getEmail());
        assertEquals("New Field", result.getFieldOfStudy());
        verify(candidateRepository).save(existing);
    }

    @Test
    void updateCandidate_whenNotFound_shouldThrowAndNotSave() {
        when(candidateRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                candidateService.updateCandidate(99L, new Candidate("X", "x@email.com", "Y")));

        verify(candidateRepository, never()).save(any(Candidate.class));
    }

    // ---------- deleteCandidate ----------

    @Test
    void deleteCandidate_shouldCallRepository() {
        candidateService.deleteCandidate(5L);

        verify(candidateRepository, times(1)).deleteById(5L);
    }

    // ---------- getCandidatesByFieldOfStudy ----------

    @Test
    void getCandidatesByFieldOfStudy_shouldReturnOnlyMatching() {
        // ARRANGE
        Candidate cs1 = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        Candidate cs2 = new Candidate("Tom Bakker", "tom@email.com", "Computer Science");
        Candidate math = new Candidate("Sara Jansen", "sara@email.com", "Mathematics");
        when(candidateRepository.findAll()).thenReturn(Arrays.asList(cs1, cs2, math));

        // ACT
        List<Candidate> result = candidateService.getCandidatesByFieldOfStudy("Computer Science");

        // ASSERT
        assertEquals(2, result.size());
        assertTrue(result.contains(cs1));
        assertTrue(result.contains(cs2));
        assertFalse(result.contains(math));  // Filtered out!
    }

    @Test
    void getCandidatesByFieldOfStudy_shouldBeCaseInsensitive() {
        Candidate cs = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        Candidate math = new Candidate("Sara Jansen", "sara@email.com", "Mathematics");
        when(candidateRepository.findAll()).thenReturn(Arrays.asList(cs, math));

        List<Candidate> result = candidateService.getCandidatesByFieldOfStudy("computer science");

        assertEquals(1, result.size());
        assertEquals("Megan Clark", result.get(0).getName());
    }

    // ---------- searchByName ----------

    @Test
    void searchByName_shouldBeCaseInsensitive() {
        Candidate megan = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        Candidate tom = new Candidate("Tom Bakker", "tom@email.com", "Data Science");
        when(candidateRepository.findAll()).thenReturn(Arrays.asList(megan, tom));

        List<Candidate> result = candidateService.searchByName("MEGAN");

        assertEquals(1, result.size());
        assertEquals("Megan Clark", result.get(0).getName());
    }

    @Test
    void getCandidatesByFieldOfStudy_whenFieldIsNull_shouldNotCrash() {
        Candidate noField = new Candidate("No Field", "nofield@email.com", null);
        Candidate cs = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        when(candidateRepository.findAll()).thenReturn(Arrays.asList(noField, cs));

        List<Candidate> result = candidateService.getCandidatesByFieldOfStudy("Computer Science");

        assertEquals(1, result.size());
        assertEquals("Megan Clark", result.get(0).getName());
    }

    // ---------- searchByEmail ----------

    @Test
    void searchByEmail_shouldMatchPartOfEmailCaseInsensitive() {
        Candidate megan = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        Candidate tom = new Candidate("Tom Bakker", "tom@company.nl", "Data Science");
        when(candidateRepository.findAll()).thenReturn(Arrays.asList(megan, tom));

        List<Candidate> result = candidateService.searchByEmail("EMAIL.COM");

        assertEquals(1, result.size());
        assertEquals("megan@email.com", result.get(0).getEmail());
    }
}
