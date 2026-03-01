package com.example.eventservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParticipationDTO {

    private Long id;
    private Long eventId;
    private String userEmail;
    private LocalDateTime registrationDate;
}
