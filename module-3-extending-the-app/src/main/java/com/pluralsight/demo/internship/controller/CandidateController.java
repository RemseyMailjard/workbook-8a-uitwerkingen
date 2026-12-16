package com.pluralsight.demo.internship.controller;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.service.CandidateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@CrossOrigin(origins = "*")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    // Module 2 - Exercise "Changing an Endpoint", step 1
    // GET /api/candidates                                  -> all candidates
    // GET /api/candidates?fieldOfStudy=Computer%20Science  -> only Computer Science candidates
    @GetMapping
    public ResponseEntity<List<Candidate>> getAllCandidates(
            @RequestParam(required = false) String fieldOfStudy) {
        List<Candidate> candidates;
        if (fieldOfStudy != null) {
            candidates = candidateService.getCandidatesByFieldOfStudy(fieldOfStudy);
        } else {
            candidates = candidateService.getAllCandidates();
        }
        return ResponseEntity.ok(candidates);
    }

    // Module 3 - Exercise "Adding Functionality", step 2
    // GET /api/candidates/search/name/megan
    @GetMapping("/search/name/{name}")
    public ResponseEntity<List<Candidate>> searchByName(@PathVariable String name) {
        List<Candidate> results = candidateService.searchByName(name);
        return ResponseEntity.ok(results);
    }

    // Module 3 - Exercise "Adding Functionality", step 5 (on your own)
    // GET /api/candidates/search/email/example.com
    @GetMapping("/search/email/{email}")
    public ResponseEntity<List<Candidate>> searchByEmail(@PathVariable String email) {
        List<Candidate> results = candidateService.searchByEmail(email);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Candidate> getCandidateById(@PathVariable Long id) {
        Candidate candidate = candidateService.getCandidateById(id);
        return ResponseEntity.ok(candidate);
    }

    @PostMapping
    public ResponseEntity<Candidate> createCandidate(@RequestBody Candidate candidate) {
        // Same flaw: returns 200 instead of 201
        Candidate created = candidateService.createCandidate(candidate);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Candidate> updateCandidate(
            @PathVariable Long id,
            @RequestBody Candidate candidate) {
        Candidate updated = candidateService.updateCandidate(id, candidate);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCandidate(@PathVariable Long id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }
}
