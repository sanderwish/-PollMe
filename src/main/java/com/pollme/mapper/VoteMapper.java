package com.pollme.mapper;

import com.pollme.dto.response.VoteResponse;
import com.pollme.entity.Vote;
import org.springframework.stereotype.Component;

@Component
public class VoteMapper {

    public VoteResponse toResponse(Vote vote) {
        return new VoteResponse(
                vote.getId(),
                vote.getVoter().getId(),
                vote.getElection().getId(),
                vote.getElectionOption().getId(),
                vote.getElectionOption().getName(),
                vote.getVotedAt()
        );
    }
}
