package com.example.eventservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MarkAttendanceRequest {
    @NotBlank(message = "Status is required")
    private String status; // ATTENDED or NO_SHOW

    private String rolePlayed;

    private Integer hoursContributed;
}
