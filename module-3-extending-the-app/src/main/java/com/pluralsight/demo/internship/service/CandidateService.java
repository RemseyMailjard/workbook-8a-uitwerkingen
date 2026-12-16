package com.pluralsight.demo.internship.service;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.repository.CandidateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    // Module 3 - Exercise "Changing the Model and Working with Config Values", step 3
    @Value("${candidates.visible-by-default}")
    private boolean visibleByDefault;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    public Candidate getCandidateById(Long id) {
        // Same flaw as InternshipService for consistency
        return candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + id));
    }

    public Candidate createCandidate(Candidate candidate) {
        candidate.setRegisteredAt(LocalDateTime.now());   // Module 3 - "Adding to the Data Model"
        candidate.setVisible(visibleByDefault);           // Module 3 - "Working with Config Values"
        return candidateRepository.save(candidate);
    }

    public Candidate updateCandidate(Long id, Candidate updatedCandidate) {
        Candidate existing = getCandidateById(id);
        existing.setName(updatedCandidate.getName());
        existing.setEmail(updatedCandidate.getEmail());
        existing.setFieldOfStudy(updatedCandidate.getFieldOfStudy());
        return candidateRepository.save(existing);
    }

    public void deleteCandidate(Long id) {
        candidateRepository.deleteById(id);
    }

    // Module 2 - Exercise "Changing an Endpoint"
    public List<Candidate> getCandidatesByFieldOfStudy(String fieldOfStudy) {
        return candidateRepository.findAll().stream()
                .filter(c -> c.getFieldOfStudy() != null
                        && c.getFieldOfStudy().equalsIgnoreCase(fieldOfStudy))
                .collect(Collectors.toList());
    }

    // Module 3 - Exercise "Adding Functionality", step 3
    public List<Candidate> searchByName(String name) {
        return candidateRepository.findAll().stream()
                // null check prevents a NullPointerException for candidates without a name
                .filter(c -> c.getName() != null
                        && c.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Module 3 - Exercise "Adding Functionality", step 5 (on your own): search by email
    public List<Candidate> searchByEmail(String email) {
        return candidateRepository.findAll().stream()
                .filter(c -> c.getEmail() != null
                        && c.getEmail().toLowerCase().contains(email.toLowerCase()))
                .collect(Collectors.toList());
    }
}
