package com.example.adminservice.repository;

import com.example.adminservice.model.Voter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // Import this

@Repository
public interface VoterRepository extends JpaRepository<Voter, Long> {

    /**
     * This is the new custom method.
     * Spring Data JPA automatically creates the query to find a Voter
     * by their unique voterId field.
     */
    Optional<Voter> findByVoterId(String voterId);
}