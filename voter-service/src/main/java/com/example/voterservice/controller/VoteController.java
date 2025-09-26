package com.example.voterservice.controller;

import com.example.voterservice.dto.Candidate;
import com.example.voterservice.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class VoteController {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping("/results")
    public Map<String, Long> getResults() {
        try {
            // 1. Get all candidates from the admin-service
            String adminServiceUrl = "http://admin-service/candidates";
            Candidate[] candidates = restTemplate.getForObject(adminServiceUrl, Candidate[].class);

            if (candidates == null) {
                return Collections.singletonMap("Error", 0L);
            }

            // 2. For each candidate, count the votes from our database
            return Arrays.stream(candidates)
                    .collect(Collectors.toMap(
                            Candidate::getName,
                            candidate -> voteRepository.countByCandidateId(candidate.getId())
                    ));
        } catch (Exception e) {
            return Collections.singletonMap("Error communicating with admin-service", 0L);
        }
    }
}