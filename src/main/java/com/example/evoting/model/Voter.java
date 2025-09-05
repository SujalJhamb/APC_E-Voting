package com.example.evoting.model;

public class Voter {
    private Long id;
    private String name;
    private boolean hasVoted;

    // Constructors
    public Voter() {}

    public Voter(Long id, String name, boolean hasVoted) {
        this.id = id;
        this.name = name;
        this.hasVoted = hasVoted;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean getHasVoted() {
        return hasVoted;
    }

    public void setHasVoted(boolean hasVoted) {
        this.hasVoted = hasVoted;
    }

    @Override
    public String toString() {
        return "Voter{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", hasVoted=" + hasVoted +
                '}';
    }
}
