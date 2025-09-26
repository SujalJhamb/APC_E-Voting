package com.example.voterservice.repository;

import com.example.voterservice.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    long countByCandidateId(Long candidateId);

    // --- EDIT: New method to check if a voter has already voted ---
    boolean existsByVoterId(String voterId);
}