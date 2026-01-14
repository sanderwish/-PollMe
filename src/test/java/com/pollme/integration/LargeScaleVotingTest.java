package com.pollme.integration;

import com.pollme.dto.response.ElectionResultResponse;
import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import com.pollme.entity.Vote;
import com.pollme.entity.Voter;
import com.pollme.repository.ElectionOptionRepository;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import com.pollme.repository.VoterRepository;
import com.pollme.service.ElectionService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LargeScaleVotingTest {

    private static final int CANDIDATE_COUNT = 8;
    private static final int VOTER_COUNT = 1_000_000;
    private static final int BATCH_SIZE = 10_000;

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private ElectionOptionRepository electionOptionRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private ElectionService electionService;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        voteRepository.deleteAll();
        electionOptionRepository.deleteAll();
        electionRepository.deleteAll();
        voterRepository.deleteAll();
    }

    @Test
    @Transactional
    void largeScaleElection_OneMillionVoters_EightCandidates() {
        Random random = new Random(42); // Fixed seed for reproducibility

        // 1. Create election
        Election election = new Election();
        election.setName("Pybory Wrezydenckie 2025");
        election.setDescription("Test na dużą skalę");
        election.setStartDate(LocalDateTime.now().minusDays(1));
        election.setEndDate(LocalDateTime.now().plusDays(7));
        election.setActive(true);
        election = electionRepository.save(election);

        System.out.println("Created election: " + election.getId());

        String[] candidateNames = {
                "Tafał Rrzaskowski",
                "Narol Kawrocki",
                "Mławomir Sentzen",
                "Brzegorz Graun",
                "Hymot Szołownia",
                "Zadrian Andberg",
                "Bagdalena Miejat",
                "Srzysztof Ktanowski",
                "Soanna Jenyszyn",
                "Jarek Makubiak"
        };

        List<ElectionOption> candidates = new ArrayList<>();
        for (int i = 0; i < CANDIDATE_COUNT; i++) {
            ElectionOption option = new ElectionOption();
            option.setElection(election);
            option.setName(candidateNames[i]);
            option.setDescription("Kandydat nr " + (i + 1));
            candidates.add(electionOptionRepository.save(option));
        }

        long[] voteCounts = new long[CANDIDATE_COUNT];
        long startTime = System.currentTimeMillis();

        for (int batch = 0; batch < VOTER_COUNT / BATCH_SIZE; batch++) {
            List<Voter> voters = new ArrayList<>(BATCH_SIZE);
            List<Vote> votes = new ArrayList<>(BATCH_SIZE);

            for (int i = 0; i < BATCH_SIZE; i++) {
                int globalIndex = batch * BATCH_SIZE + i;

                Voter voter = new Voter();
                voter.setPesel(String.format("%011d", globalIndex));
                voter.setFirstName("Voter" + globalIndex);
                voter.setLastName("Test");
                voter.setBlocked(false);
                voters.add(voter);
            }

            voterRepository.saveAll(voters);
            entityManager.flush();

            for (Voter voter : voters) {
                int candidateIndex = random.nextInt(CANDIDATE_COUNT);
                voteCounts[candidateIndex]++;

                Vote vote = new Vote();
                vote.setVoter(voter);
                vote.setElection(election);
                vote.setElectionOption(candidates.get(candidateIndex));
                votes.add(vote);
            }

            voteRepository.saveAll(votes);
            entityManager.flush();
            entityManager.clear();
        }


        assertEquals(VOTER_COUNT, voterRepository.count());
        assertEquals(VOTER_COUNT, voteRepository.count());

        startTime = System.currentTimeMillis();
        ElectionResultResponse results = electionService.getElectionResults(election.getId());
        long queryTime = System.currentTimeMillis() - startTime;
        System.out.printf("Retrieved results in %d ms%n", queryTime);

        assertNotNull(results);
        assertEquals(election.getId(), results.getElectionId());
        assertEquals(VOTER_COUNT, results.getTotalVotes());
        assertEquals(CANDIDATE_COUNT, results.getResults().size());

        System.out.println("\n=== ELECTION RESULTS ===");
        System.out.printf("Total votes: %,d%n%n", results.getTotalVotes());

        long totalFromResults = results.getResults().stream()
                .peek(result -> System.out.printf("%d. %-20s: %,10d votes (%5.2f%%)%n",
                        results.getResults().indexOf(result) + 1,
                        result.getOptionName(),
                        result.getVoteCount(),
                        result.getPercentage()))
                .mapToLong(ElectionResultResponse.OptionResult::getVoteCount)
                .sum();

        // long totalFromResults = 0;
        // for (int i = 0; i < results.getResults().size(); i++) {
        //     ElectionResultResponse.OptionResult result = results.getResults().get(i);
        //     totalFromResults += result.getVoteCount();
        //     System.out.printf("%d. %-20s: %,10d votes (%5.2f%%)%n",
        //             i + 1,
        //             result.getOptionName(),
        //             result.getVoteCount(),
        //             result.getPercentage());
        // }

        assertEquals(VOTER_COUNT, totalFromResults);

        // Verify expected distribution (with fixed seed, results should be predictable)
        System.out.println("\n=== EXPECTED vs ACTUAL ===");
        for (int i = 0; i < CANDIDATE_COUNT; i++) {
            ElectionOption candidate = candidates.get(i);
            long expected = voteCounts[i];

            // Find actual result for this candidate
            long actual = results.getResults().stream()
                    .filter(r -> r.getOptionId().equals(candidate.getId()))
                    .findFirst()
                    .map(ElectionResultResponse.OptionResult::getVoteCount)
                    .orElse(0L);

            System.out.printf("%-20s: expected %,10d, actual %,10d %s%n",
                    candidate.getName(),
                    expected,
                    actual,
                    expected == actual ? "OK" : "MISMATCH!");

            assertEquals(expected, actual, "Vote count mismatch for " + candidate.getName());
        }

        // Results should be sorted by vote count descending
        for (int i = 0; i < results.getResults().size() - 1; i++) {
            assertTrue(
                    results.getResults().get(i).getVoteCount() >= results.getResults().get(i + 1).getVoteCount(),
                    "Results should be sorted by vote count descending"
            );
        }

        System.out.println("\nTest completed successfully!");
    }
}
