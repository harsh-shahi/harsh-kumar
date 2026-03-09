package com.example.eventservice.dto;

import com.example.eventservice.entity.ParticipationStatus;
import com.example.eventservice.entity.WaitlistStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParticipationDTO {

    private String id;
    private String eventId;
    private String volunteerId;
    private ParticipationStatus status;
    private WaitlistStatus waitlistStatus;
    private Integer hoursContributed;
    private String rolePlayed;
    private Boolean isAttended;
    private LocalDateTime registeredAt;
    private LocalDateTime updatedAt;
    private LocalDateTime attendedAt;
}
