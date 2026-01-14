package com.pollme.service;

import com.pollme.dto.request.CreateVoterRequest;
import com.pollme.dto.response.VoterResponse;
import com.pollme.entity.Voter;
import com.pollme.exception.DuplicateResourceException;
import com.pollme.exception.ResourceNotFoundException;
import com.pollme.mapper.VoterMapper;
import com.pollme.repository.VoterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VoterService {

    private final VoterRepository voterRepository;
    private final VoterMapper voterMapper;
    private final EntityFinder entityFinder;

    @Transactional
    public VoterResponse createVoter(CreateVoterRequest request) {
        if (voterRepository.existsByPesel(request.getPesel())) {
            throw new DuplicateResourceException("Voter with PESEL " + request.getPesel() + " already exists");
        }

        Voter voter = voterMapper.toEntity(request);
        Voter savedVoter = voterRepository.save(voter);
        return voterMapper.toResponse(savedVoter);
    }

    @Transactional(readOnly = true)
    public VoterResponse getVoterById(Long id) {
        Voter voter = entityFinder.findVoterById(id);
        return voterMapper.toResponse(voter);
    }

    @Transactional(readOnly = true)
    public VoterResponse getVoterByPesel(String pesel) {
        Voter voter = voterRepository.findByPesel(pesel)
                .orElseThrow(() -> new ResourceNotFoundException("Voter with PESEL " + pesel + " not found"));
        return voterMapper.toResponse(voter);
    }

    @Transactional(readOnly = true)
    public List<VoterResponse> getAllVoters() {
        return voterRepository.findAll().stream()
                .map(voterMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public VoterResponse blockVoter(Long id) {
        Voter voter = entityFinder.findVoterById(id);
        voter.setBlocked(true);
        Voter updatedVoter = voterRepository.save(voter);
        return voterMapper.toResponse(updatedVoter);
    }

    @Transactional
    public VoterResponse unblockVoter(Long id) {
        Voter voter = entityFinder.findVoterById(id);
        voter.setBlocked(false);
        Voter updatedVoter = voterRepository.save(voter);
        return voterMapper.toResponse(updatedVoter);
    }
}
