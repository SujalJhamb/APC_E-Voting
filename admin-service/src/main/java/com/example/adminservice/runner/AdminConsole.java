package com.example.adminservice.runner;

import com.example.adminservice.model.Candidate;
import com.example.adminservice.model.Voter;
import com.example.adminservice.repository.CandidateRepository;
import com.example.adminservice.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

@Component
public class AdminConsole implements CommandLineRunner {

    @Autowired
    private CandidateRepository candidateRepository;
    @Autowired
    private VoterRepository voterRepository;

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n--- 🖥️ E-VOTING ADMIN CONSOLE 🖥️ ---");

        if (candidateRepository.count() == 0) {
            candidateRepository.saveAll(List.of(
                    new Candidate("Aarav Sharma"),
                    new Candidate("Priya Patel"),
                    new Candidate("Rohan Das")
            ));
        }

        while (true) {
            printMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1": addCandidate(scanner); break;
                case "2": deleteCandidate(scanner); break;
                case "3": viewCandidates(); break;
                case "4": addVoter(scanner); break;
                case "5": deleteVoter(scanner); break;
                case "6": viewVoters(); break;
                case "7": viewResults(); break;
                case "8":
                    System.out.println("Exiting Admin Console. Goodbye!");
                    System.exit(0);
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- ADMIN MENU ---");
        System.out.println("1. Add Candidate");
        System.out.println("2. Delete Candidate");
        System.out.println("3. View All Candidates");
        System.out.println("--------------------");
        System.out.println("4. Add Voter");
        System.out.println("5. Delete Voter");
        System.out.println("6. View All Voters");
        System.out.println("--------------------");
        System.out.println("7. View Election Results");
        System.out.println("8. Exit");
    }

    private void addCandidate(Scanner scanner) {
        System.out.print("Enter new candidate's name: ");
        String name = scanner.nextLine();
        if (name != null && !name.trim().isEmpty()) {
            candidateRepository.save(new Candidate(name));
            System.out.println("✅ Candidate '" + name + "' added successfully.");
        } else {
            System.out.println("❌ Candidate name cannot be empty.");
        }
    }

    private void deleteCandidate(Scanner scanner) {
        viewCandidates();
        System.out.print("Enter the ID of the candidate to delete: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            if (candidateRepository.existsById(id)) {
                candidateRepository.deleteById(id);
                System.out.println("✅ Candidate with ID " + id + " deleted successfully.");
            } else {
                System.out.println("❌ Candidate with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format. Please enter a number.");
        }
    }

    private void viewCandidates() {
        System.out.println("\n--- List of Candidates ---");
        List<Candidate> candidates = candidateRepository.findAll();
        if (candidates.isEmpty()) {
            System.out.println("No candidates found.");
        } else {
            candidates.forEach(c -> System.out.println("ID: " + c.getId() + ", Name: " + c.getName()));
        }
    }

    private void addVoter(Scanner scanner) {
        System.out.print("Enter new voter's name: ");
        String name = scanner.nextLine();
        if (name != null && !name.trim().isEmpty()) {
            String voterId = "VOT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            voterRepository.save(new Voter(name, voterId));
            System.out.println("✅ Voter '" + name + "' added with Voter ID: " + voterId);
        } else {
            System.out.println("❌ Voter name cannot be empty.");
        }
    }

    private void deleteVoter(Scanner scanner) {
        viewVoters();
        System.out.print("Enter the ID of the voter to delete: ");
        try {
            Long id = Long.parseLong(scanner.nextLine());
            if (voterRepository.existsById(id)) {
                voterRepository.deleteById(id);
                System.out.println("✅ Voter with ID " + id + " deleted successfully.");
            } else {
                System.out.println("❌ Voter with ID " + id + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format. Please enter a number.");
        }
    }

    private void viewVoters() {
        System.out.println("\n--- List of Registered Voters ---");
        List<Voter> voters = voterRepository.findAll();
        if (voters.isEmpty()) {
            System.out.println("No voters found.");
        } else {
            voters.forEach(v -> System.out.println("ID: " + v.getId() + ", Name: " + v.getName() + ", VoterID: " + v.getVoterId()));
        }
    }

    // --- THIS IS THE UPDATED METHOD ---
    private void viewResults() {
        System.out.println("\n--- 📊 ELECTION RESULTS 📊 ---");
        System.out.println("Fetching results from Voter Service...");

        try {
            RestTemplate restTemplate = new RestTemplate();
            // Note: We use localhost here because this RestTemplate is not @LoadBalanced
            // In a more complex setup, you'd inject the @LoadBalanced RestTemplate bean.
            String voterServiceUrl = "http://localhost:8082/results";

            // Use ParameterizedTypeReference to correctly handle the Map<String, Long> response
            ResponseEntity<Map<String, Long>> response = restTemplate.exchange(
                    voterServiceUrl,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<Map<String, Long>>() {}
            );

            Map<String, Long> results = response.getBody();

            if (results == null || results.isEmpty()) {
                System.out.println("No results available yet.");
                return;
            }

            System.out.println("\n--- Final Vote Count ---");
            results.forEach((candidateName, voteCount) ->
                    System.out.println(candidateName + ": " + voteCount + " votes")
            );

        } catch (Exception e) {
            System.out.println("❌ Could not connect to voter-service. Is it running?");
        }
    }
}