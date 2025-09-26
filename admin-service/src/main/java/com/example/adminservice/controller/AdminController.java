package com.example.adminservice.controller;

import com.example.adminservice.model.Candidate;
import com.example.adminservice.repository.CandidateRepository;
import com.example.adminservice.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AdminController {

    @Autowired
    private CandidateRepository candidateRepository;

    // This is the new dependency for the VoterRepository
    @Autowired
    private VoterRepository voterRepository;

    /**
     * This endpoint provides the list of all candidates to the voter-service.
     */
    @GetMapping("/candidates")
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        List<Candidate> candidates = candidateRepository.findAll();
        return ResponseEntity.ok(candidates);
    }

    /**
     * This is the new endpoint for validating a voter's existence.
     * It returns an HTTP 200 (OK) if the voter is found,
     * and an HTTP 404 (Not Found) if the voter does not exist.
     */
    @GetMapping("/voters/validate/{voterId}")
    public ResponseEntity<Void> validateVoter(@PathVariable String voterId) {
        return voterRepository.findByVoterId(voterId)
                .map(voter -> new ResponseEntity<Void>(HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}