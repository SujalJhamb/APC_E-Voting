package com.example.evoting.repository;

import com.example.evoting.model.Candidate;
import com.example.evoting.model.Voter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class VotingRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // RowMapper for Candidate
    private static final class CandidateRowMapper implements RowMapper<Candidate> {
        @Override
        public Candidate mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Candidate(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getInt("vote_count")
            );
        }
    }

    // RowMapper for Voter
    private static final class VoterRowMapper implements RowMapper<Voter> {
        @Override
        public Voter mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Voter(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getBoolean("has_voted")
            );
        }
    }

    // === Candidate CRUD Operations ===
    public List<Candidate> findAllCandidates() {
        return jdbcTemplate.query("SELECT * FROM candidates", new CandidateRowMapper());
    }

    public Optional<Candidate> findCandidateById(Long id) {
        List<Candidate> candidates = jdbcTemplate.query(
                "SELECT * FROM candidates WHERE id = ?",
                new Object[]{id},
                new CandidateRowMapper()
        );
        return candidates.stream().findFirst();
    }

    public int incrementVoteCount(Long candidateId) {
        return jdbcTemplate.update("UPDATE candidates SET vote_count = vote_count + 1 WHERE id = ?", candidateId);
    }

    // === Voter CRUD Operations ===
    public List<Voter> findAllVoters() {
        return jdbcTemplate.query("SELECT * FROM voters", new VoterRowMapper());
    }

    public Optional<Voter> findVoterById(Long id) {
        List<Voter> voters = jdbcTemplate.query(
                "SELECT * FROM voters WHERE id = ?",
                new Object[]{id},
                new VoterRowMapper()
        );
        return voters.stream().findFirst();
    }

    public int saveVoter(Voter voter) {
        return jdbcTemplate.update("INSERT INTO voters (name) VALUES (?)", voter.getName());
    }

    public int updateVoterStatus(Long voterId) {
        return jdbcTemplate.update("UPDATE voters SET has_voted = TRUE WHERE id = ?", voterId);
    }
}
