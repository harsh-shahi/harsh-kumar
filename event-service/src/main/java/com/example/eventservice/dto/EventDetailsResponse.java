package com.example.eventservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventDetailsResponse {
    
    private EventData event;
    private OrganizerInfo organizer;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EventData {
        private String eventId;
        private String title;
        private String description;
        private LocationData location;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer requiredVolunteers;
        private Integer spotsFilled;
        private String status;
        private List<String> tags;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LocationData {
        private String name;
        private String address;
        private Double lat;
        private Double lng;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrganizerInfo {
        private String organizerId;
        private String organizationName;
    }
}
