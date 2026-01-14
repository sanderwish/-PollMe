package com.pollme.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoterResponse {

    private Long id;
    private String pesel;
    private String firstName;
    private String lastName;
    private Boolean blocked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
