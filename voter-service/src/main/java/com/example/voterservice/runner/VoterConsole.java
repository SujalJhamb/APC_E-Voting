package com.example.voterservice.runner;

import com.example.voterservice.dto.Candidate;
import com.example.voterservice.model.Vote;
import com.example.voterservice.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.Scanner;

@Component
public class VoterConsole implements CommandLineRunner {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private VoteRepository voteRepository;

    private Candidate[] candidatesCache;

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- 🗳️ E-VOTING VOTER CONSOLE 🗳️ ---");

        while (true) {
            System.out.println("\n--- VOTER MENU ---");
            System.out.println("1. View Candidates");
            System.out.println("2. Cast Your Vote");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewCandidates();
                    break;
                case "2":
                    castVote(scanner);
                    break;
                case "3":
                    System.out.println("Exiting Voter Console. Goodbye!");
                    System.exit(0);
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void viewCandidates() {
        System.out.println("\nFetching candidates from Admin Service...");
        try {
            String adminServiceUrl = "http://admin-service/candidates";
            candidatesCache = restTemplate.getForObject(adminServiceUrl, Candidate[].class);

            if (candidatesCache == null || candidatesCache.length == 0) {
                System.out.println("No candidates are available for this election.");
                return;
            }

            System.out.println("--- Candidates for Election ---");
            Arrays.stream(candidatesCache).forEach(c ->
                    System.out.println("ID: " + c.getId() + ", Name: " + c.getName())
            );

        } catch (Exception e) {
            System.out.println("❌ Could not fetch candidates. Please ensure 'admin-service' is running.");
            candidatesCache = null;
        }
    }

    private void castVote(Scanner scanner) {
        if (candidatesCache == null) {
            System.out.println("Please view candidates first (Option 1) to load the list.");
            return;
        }

        System.out.print("Enter your Voter ID to continue: ");
        String voterId = scanner.nextLine();

        try {
            String validationUrl = "http://admin-service/voters/validate/" + voterId;
            restTemplate.getForEntity(validationUrl, Void.class);
            System.out.println("✅ Voter ID '" + voterId + "' validated successfully.");
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                System.out.println("❌ Voter ID not found. You are not registered to vote.");
            } else {
                System.out.println("❌ Could not validate voter. Please ensure 'admin-service' is running.");
            }
            return;
        } catch (Exception e) {
            System.out.println("❌ An error occurred during validation. Please try again.");
            return;
        }

        // --- EDIT: New check to prevent duplicate voting ---
        if (voteRepository.existsByVoterId(voterId)) {
            System.out.println("❌ You have already cast your vote. You cannot vote more than once.");
            return;
        }

        System.out.print("Enter the ID of the candidate you wish to vote for: ");
        try {
            long candidateId = scanner.nextLong();
            scanner.nextLine(); // Consume the rest of the line

            boolean isValidId = Arrays.stream(candidatesCache)
                    .anyMatch(c -> c.getId() == candidateId);

            if (isValidId) {
                // --- EDIT: Pass the voterId when saving the vote ---
                voteRepository.save(new Vote(candidateId, voterId));
                System.out.println("✅ Thank you! Your vote has been cast successfully.");
            } else {
                System.out.println("❌ Invalid Candidate ID. Please try again.");
            }
        } catch (InputMismatchException e) {
            System.out.println("❌ Invalid input. Please enter a numeric ID.");
            scanner.nextLine(); // Clear the invalid input
        }
    }
}