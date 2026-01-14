package com.pollme.mapper;

import com.pollme.dto.request.CreateElectionRequest;
import com.pollme.dto.response.ElectionResponse;
import com.pollme.entity.Election;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ElectionMapper {

    private final ElectionOptionMapper electionOptionMapper;

    public Election toEntity(CreateElectionRequest request) {
        Election election = new Election();
        election.setName(request.getName());
        election.setDescription(request.getDescription());
        election.setStartDate(request.getStartDate());
        election.setEndDate(request.getEndDate());
        election.setActive(true);
        return election;
    }

    public ElectionResponse toResponse(Election election) {
        return new ElectionResponse(
                election.getId(),
                election.getName(),
                election.getDescription(),
                election.getStartDate(),
                election.getEndDate(),
                election.getActive(),
                election.getOptions().stream()
                        .map(electionOptionMapper::toResponse)
                        .collect(Collectors.toList()),
                election.getCreatedAt(),
                election.getUpdatedAt()
        );
    }
}
