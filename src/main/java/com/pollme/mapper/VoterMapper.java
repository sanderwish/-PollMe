package com.pollme.mapper;

import com.pollme.dto.request.CreateVoterRequest;
import com.pollme.dto.response.VoterResponse;
import com.pollme.entity.Voter;
import org.springframework.stereotype.Component;

@Component
public class VoterMapper {

    public Voter toEntity(CreateVoterRequest request) {
        Voter voter = new Voter();
        voter.setPesel(request.getPesel());
        voter.setFirstName(request.getFirstName());
        voter.setLastName(request.getLastName());
        voter.setBlocked(false);
        return voter;
    }

    public VoterResponse toResponse(Voter voter) {
        return new VoterResponse(
                voter.getId(),
                voter.getPesel(),
                voter.getFirstName(),
                voter.getLastName(),
                voter.getBlocked(),
                voter.getCreatedAt(),
                voter.getUpdatedAt()
        );
    }
}
