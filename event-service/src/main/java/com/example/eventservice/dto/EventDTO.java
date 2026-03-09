package com.example.eventservice.dto;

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
public class EventDTO {
    private String id;
    private String organizerId;
    private String title;
    private String description;
    private String location;
    private String city;
    private Double latitude;
    private Double longitude;
    private LocalDateTime eventDate;
    private LocalDateTime eventEndDate;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private String status;
    private Set<String> tags;
    private Boolean isFeatured;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
