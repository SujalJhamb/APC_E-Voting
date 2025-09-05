package com.example.evoting.controller;

import com.example.evoting.model.Candidate;
import com.example.evoting.model.Voter;
import com.example.evoting.service.VotingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class VotingController {

    @Autowired
    private VotingService votingService;

    // === Voter Endpoints ===

    @PostMapping("/voters")
    public ResponseEntity<String> registerVoter(@RequestBody Voter voter) {
        try {
            votingService.registerVoter(voter);
            return ResponseEntity.status(HttpStatus.CREATED).body("Voter registered successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/voters")
    public List<Voter> getAllVoters() {
        return votingService.getAllVoters();
    }

    // === Candidate Endpoints ===

    @GetMapping("/candidates")
    public List<Candidate> getAllCandidates() {
        return votingService.getAllCandidates();
    }

    // === Voting and Results Endpoints ===

    @PostMapping("/vote")
    public ResponseEntity<String> castVote(@RequestBody Map<String, Long> payload) {
        try {
            Long voterId = payload.get("voterId");
            Long candidateId = payload.get("candidateId");
            if (voterId == null || candidateId == null) {
                return ResponseEntity.badRequest().body("Both voterId and candidateId are required.");
            }
            String result = votingService.castVote(voterId, candidateId);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/results")
    public List<Candidate> getResults() {
        return votingService.getElectionResults();
    }
}
