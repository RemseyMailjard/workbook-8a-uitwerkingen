package com.pluralsight.demo.internship.repository;

import com.pluralsight.demo.internship.model.Candidate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CandidateRepositoryTest {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void save_shouldPersistCandidate() {
        // ARRANGE
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com", "Computer Science");

        // ACT: write through the repository
        Candidate saved = candidateRepository.save(candidate);

        // ASSERT: read through the entity manager
        assertNotNull(saved.getId());  // ID was generated
        Candidate found = entityManager.find(Candidate.class, saved.getId());
        assertNotNull(found);
        assertEquals("Megan Clark", found.getName());
        assertEquals("megan@email.com", found.getEmail());
        assertEquals("Computer Science", found.getFieldOfStudy());
    }

    @Test
    void save_shouldPersistAllFields() {
        // ARRANGE
        LocalDateTime registeredAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Candidate candidate = new Candidate("Megan Clark", "megan@email.com", "Computer Science");
        candidate.setRegisteredAt(registeredAt);
        candidate.setVisible(true);

        // ACT
        Candidate saved = candidateRepository.save(candidate);
        entityManager.flush();
        entityManager.clear();  // Force a real read from the database, not the cache

        // ASSERT
        Candidate found = entityManager.find(Candidate.class, saved.getId());
        assertEquals("Megan Clark", found.getName());
        assertEquals("megan@email.com", found.getEmail());
        assertEquals("Computer Science", found.getFieldOfStudy());
        assertEquals(registeredAt, found.getRegisteredAt());
        assertTrue(found.isVisible());
    }

    @Test
    void findById_shouldReturnCandidate() {
        // ARRANGE
        Candidate saved = entityManager.persistAndFlush(
                new Candidate("Tom Bakker", "tom@email.com", "Data Science"));

        // ACT
        Optional<Candidate> found = candidateRepository.findById(saved.getId());

        // ASSERT
        assertTrue(found.isPresent());
        assertEquals("Tom Bakker", found.get().getName());
        assertEquals("tom@email.com", found.get().getEmail());
    }

    @Test
    void findById_whenNotExists_shouldReturnEmpty() {
        Optional<Candidate> found = candidateRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    void findAll_shouldReturnAllCandidates() {
        // ARRANGE
        entityManager.persist(new Candidate("Candidate 1", "c1@email.com", "Field 1"));
        entityManager.persist(new Candidate("Candidate 2", "c2@email.com", "Field 2"));
        entityManager.persist(new Candidate("Candidate 3", "c3@email.com", "Field 3"));
        entityManager.flush();

        // ACT
        List<Candidate> all = candidateRepository.findAll();

        // ASSERT
        assertEquals(3, all.size());
    }

    @Test
    void update_shouldPersistChanges() {
        // ARRANGE: persist via the entity manager
        Candidate saved = entityManager.persistAndFlush(
                new Candidate("Old Name", "old@email.com", "Computer Science"));
        Long id = saved.getId();
        entityManager.clear();

        // ACT: retrieve, change and save via the repository
        Candidate toUpdate = candidateRepository.findById(id).orElseThrow();
        toUpdate.setName("New Name");
        toUpdate.setEmail("new@email.com");
        candidateRepository.save(toUpdate);
        entityManager.flush();
        entityManager.clear();

        // ASSERT: retrieve once more via the entity manager
        Candidate found = entityManager.find(Candidate.class, id);
        assertEquals("New Name", found.getName());
        assertEquals("new@email.com", found.getEmail());
        assertEquals("Computer Science", found.getFieldOfStudy());  // Unchanged
    }

    @Test
    void delete_shouldRemoveCandidate() {
        // ARRANGE
        Candidate saved = entityManager.persistAndFlush(
                new Candidate("To Delete", "delete@email.com", "Field"));
        Long id = saved.getId();

        // ACT
        candidateRepository.deleteById(id);
        entityManager.flush();

        // ASSERT
        Optional<Candidate> found = candidateRepository.findById(id);
        assertFalse(found.isPresent());  // Deleted!
    }
}
