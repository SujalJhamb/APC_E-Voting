package com.example.voterservice.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long candidateId;

    // --- EDIT: New field to store the voter's unique ID ---
    private String voterId;

    public Vote() {}

    // --- EDIT: Updated constructor ---
    public Vote(Long candidateId, String voterId) {
        this.candidateId = candidateId;
        this.voterId = voterId;
    }

    // Getters and Setters for id and candidateId...

    // --- EDIT: New getters and setters for voterId ---
    public String getVoterId() {
        return voterId;
    }

    public void setVoterId(String voterId) {
        this.voterId = voterId;
    }
}