package com.example.eventservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateEventRequest {

    @NotBlank(message = "Event title is required")
    @Size(min = 5, max = 255, message = "Title must be between 5 and 255 characters")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotBlank(message = "Location is required")
    private String location;

    private String city;

    private Double latitude;

    private Double longitude;

    @NotNull(message = "Event start date is required")
    @FutureOrPresent(message = "Event date must be in the future")
    private LocalDateTime eventDate;

    @NotNull(message = "Event end date is required")
    private LocalDateTime eventEndDate;

    @NotNull(message = "Max participants is required")
    @Positive(message = "Max participants must be greater than 0")
    private Integer maxParticipants;

    private Set<String> tags;

    private String imageUrl;
}
