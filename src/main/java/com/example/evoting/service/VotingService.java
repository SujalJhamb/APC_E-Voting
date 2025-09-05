package com.example.evoting.service;

import com.example.evoting.model.Candidate;
import com.example.evoting.model.Voter;
import com.example.evoting.repository.VotingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VotingService {

    @Autowired
    private VotingRepository votingRepository;

    public List<Voter> getAllVoters() {
        return votingRepository.findAllVoters();
    }

    public List<Candidate> getAllCandidates() {
        return votingRepository.findAllCandidates();
    }

    public void registerVoter(Voter voter) {
        if(voter.getName() == null || voter.getName().trim().isEmpty()){
            throw new IllegalArgumentException("Voter name cannot be empty.");
        }
        votingRepository.saveVoter(voter);
    }

    @Transactional
    public String castVote(Long voterId, Long candidateId) {
        // 1. Check if voter exists and has not voted
        Voter voter = votingRepository.findVoterById(voterId)
                .orElseThrow(() -> new IllegalArgumentException("Voter not found with ID: " + voterId));

        if (voter.getHasVoted()) {
            return "Error: Voter has already cast a vote.";
        }

        // 2. Check if candidate exists
        votingRepository.findCandidateById(candidateId)
                .orElseThrow(() -> new IllegalArgumentException("Candidate not found with ID: " + candidateId));

        // 3. Update voter status and increment candidate vote count
        votingRepository.updateVoterStatus(voterId);
        votingRepository.incrementVoteCount(candidateId);

        return "Vote cast successfully by " + voter.getName() + " for candidate ID " + candidateId;
    }

    public List<Candidate> getElectionResults() {
        return votingRepository.findAllCandidates();
    }
}
