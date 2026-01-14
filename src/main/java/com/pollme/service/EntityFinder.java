package com.pollme.service;

import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import com.pollme.entity.Vote;
import com.pollme.entity.Voter;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.repository.ElectionOptionRepository;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import com.pollme.repository.VoterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EntityFinder {

    private final VoterRepository voterRepository;
    private final ElectionRepository electionRepository;
    private final ElectionOptionRepository electionOptionRepository;
    private final VoteRepository voteRepository;

    public Voter findVoterById(Long id) {
        return voterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voter with ID " + id + " not found"));
    }

    public Election findElectionById(Long id) {
        return electionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Election with ID " + id + " not found"));
    }

    public ElectionOption findElectionOptionById(Long id) {
        return electionOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Election option with ID " + id + " not found"));
    }

    public Vote findVoteById(Long id) {
        return voteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vote with ID " + id + " not found"));
    }

    public Vote findVoteByVoterAndElection(Long voterId, Long electionId) {
        return voteRepository.findByVoterIdAndElectionId(voterId, electionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vote not found for voter " + voterId + " in election " + electionId));
    }
}
