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
public class EventVolunteersResponse {
    
    private String eventId;
    private Integer requiredVolunteers;
    private Integer spotsFilled;
    private List<VolunteerItem> volunteers;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class VolunteerItem {
        private String volunteerId;
        private String fullName;
        private String status;
        private LocalDateTime signedUpAt;
    }
}
