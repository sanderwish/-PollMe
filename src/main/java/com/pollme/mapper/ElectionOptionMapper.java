package com.pollme.mapper;

import com.pollme.dto.request.CreateElectionOptionRequest;
import com.pollme.dto.response.ElectionOptionResponse;
import com.pollme.entity.Election;
import com.pollme.entity.ElectionOption;
import org.springframework.stereotype.Component;

@Component
public class ElectionOptionMapper {

    public ElectionOption toEntity(CreateElectionOptionRequest request, Election election) {
        ElectionOption option = new ElectionOption();
        option.setElection(election);
        option.setName(request.getName());
        option.setDescription(request.getDescription());
        return option;
    }

    public ElectionOptionResponse toResponse(ElectionOption option) {
        return new ElectionOptionResponse(
                option.getId(),
                option.getName(),
                option.getDescription(),
                option.getCreatedAt()
        );
    }
}
