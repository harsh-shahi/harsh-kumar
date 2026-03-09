package com.example.user_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VolunteerProfileDTO {
    private String id;
    private String bio;
    private Set<String> skills;
    private Set<String> interests;
    private Integer totalHours;
    private Integer eventsParticipated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
