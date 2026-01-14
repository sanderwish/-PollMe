package com.pollme.service;

import com.pollme.dto.request.CreateElectionRequest;
import com.pollme.dto.request.CreateElectionOptionRequest;
import com.pollme.dto.response.ElectionOptionResponse;
import com.pollme.dto.response.ElectionResponse;
import com.pollme.dto.response.ElectionResultResponse;
import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import com.pollme.exception.DuplicateResourceException;
import com.pollme.exception.VotingException;
import com.pollme.mapper.ElectionMapper;
import com.pollme.mapper.ElectionOptionMapper;
import com.pollme.repository.ElectionOptionRepository;
import com.pollme.repository.ElectionRepository;
import com.pollme.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final ElectionOptionRepository electionOptionRepository;
    private final VoteRepository voteRepository;
    private final ElectionMapper electionMapper;
    private final ElectionOptionMapper electionOptionMapper;
    private final EntityFinder entityFinder;

    @Transactional
    public ElectionResponse createElection(CreateElectionRequest request) {
        if (electionRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Election with name " + request.getName() + " already exists");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new VotingException("End date must be after start date");
        }

        Election election = electionMapper.toEntity(request);
        Election savedElection = electionRepository.save(election);
        return electionMapper.toResponse(savedElection);
    }

    @Transactional(readOnly = true)
    public ElectionResponse getElectionById(Long id) {
        Election election = entityFinder.findElectionById(id);
        return electionMapper.toResponse(election);
    }

    @Transactional(readOnly = true)
    public List<ElectionResponse> getAllElections() {
        return electionRepository.findAll().stream()
                .map(electionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ElectionResponse> getActiveElections() {
        return electionRepository.findByActiveTrue().stream()
                .map(electionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ElectionOptionResponse addElectionOption(Long electionId, CreateElectionOptionRequest request) {
        Election election = entityFinder.findElectionById(electionId);

        if (election.hasEnded()) {
            throw new VotingException("Cannot add options to an election that has ended");
        }

        if (electionOptionRepository.existsByElectionIdAndName(electionId, request.getName())) {
            throw new DuplicateResourceException(
                    "Election option with name " + request.getName() + " already exists in this election");
        }

        ElectionOption option = electionOptionMapper.toEntity(request, election);
        ElectionOption savedOption = electionOptionRepository.save(option);
        return electionOptionMapper.toResponse(savedOption);
    }

    @Transactional(readOnly = true)
    public List<ElectionOptionResponse> getElectionOptions(Long electionId) {
        Election election = entityFinder.findElectionById(electionId);

        return election.getOptions().stream()
                .map(electionOptionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ElectionResultResponse getElectionResults(Long electionId) {
        Election election = entityFinder.findElectionById(electionId);

        List<Object[]> voteCounts = voteRepository.countVotesByElectionGroupedByOption(electionId);

        Map<Long, Long> voteCountMap = new HashMap<>();
        for (Object[] row : voteCounts) {
            Long optionId = (Long) row[0];
            Long count = (Long) row[1];
            voteCountMap.put(optionId, count);
        }

        long totalVotes = voteCountMap.values().stream().mapToLong(Long::longValue).sum();

        List<ElectionOption> options = electionOptionRepository.findByElectionId(electionId);

        List<ElectionResultResponse.OptionResult> results = new ArrayList<>();
        for (ElectionOption option : options) {
            Long voteCount = voteCountMap.getOrDefault(option.getId(), 0L);
            Double percentage = totalVotes > 0 ? (voteCount * 100.0 / totalVotes) : 0.0;

            results.add(new ElectionResultResponse.OptionResult(
                    option.getId(),
                    option.getName(),
                    voteCount,
                    percentage
            ));
        }

        results.sort((a, b) -> Long.compare(b.getVoteCount(), a.getVoteCount()));

        return new ElectionResultResponse(
                election.getId(),
                election.getName(),
                totalVotes,
                results
        );
    }
}
