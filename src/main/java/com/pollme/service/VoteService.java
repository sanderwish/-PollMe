package com.pollme.service;

import com.pollme.dto.request.CastVoteRequest;
import com.pollme.dto.response.VoteResponse;
import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import com.pollme.entity.Vote;
import com.pollme.entity.Voter;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.exception.VotingException;
import com.pollme.mapper.VoteMapper;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final ElectionRepository electionRepository;
    private final VoteMapper voteMapper;
    private final EntityFinder entityFinder;

    @Transactional
    public VoteResponse castVote(CastVoteRequest request) {
        Voter voter = entityFinder.findVoterById(request.getVoterId());

        if (voter.getBlocked()) {
            throw new VotingException("Voter is blocked and cannot vote");
        }

        Election election = entityFinder.findElectionById(request.getElectionId());

        if (!election.getActive()) {
            throw new VotingException("Election is not active");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(election.getStartDate())) {
            throw new VotingException("Election has not started yet");
        }

        if (now.isAfter(election.getEndDate())) {
            throw new VotingException("Election has ended");
        }

        if (voteRepository.existsByVoterIdAndElectionId(request.getVoterId(), request.getElectionId())) {
            throw new VotingException("Voter has already voted in this election");
        }

        ElectionOption electionOption = entityFinder.findElectionOptionById(request.getElectionOptionId());

        if (!electionOption.getElection().getId().equals(request.getElectionId())) {
            throw new VotingException("Election option does not belong to the specified election");
        }

        Vote vote = new Vote();
        vote.setVoter(voter);
        vote.setElection(election);
        vote.setElectionOption(electionOption);

        Vote savedVote = voteRepository.save(vote);
        return voteMapper.toResponse(savedVote);
    }

    @Transactional(readOnly = true)
    public VoteResponse getVoteById(Long id) {
        Vote vote = entityFinder.findVoteById(id);
        return voteMapper.toResponse(vote);
    }

    @Transactional(readOnly = true)
    public List<VoteResponse> getVotesByElection(Long electionId) {
        List<Vote> votes = voteRepository.findByElectionId(electionId);
        if (votes.isEmpty() && !electionRepository.existsById(electionId)) {
            throw new ResourceNotFoundException("Election with ID " + electionId + " not found");
        }

        return votes.stream()
                .map(voteMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VoteResponse getVoterVoteInElection(Long voterId, Long electionId) {
        Vote vote = entityFinder.findVoteByVoterAndElection(voterId, electionId);
        return voteMapper.toResponse(vote);
    }
}
