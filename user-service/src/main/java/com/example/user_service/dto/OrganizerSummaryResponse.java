package com.example.user_service.dto;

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
public class OrganizerSummaryResponse {
    
    private String organizerId;
    private Integer activeEvents;
    private Integer totalVolunteersSignedUp;
    private List<RecentSignup> recentSignups;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentSignup {
        private String eventId;
        private String volunteerName;
        private LocalDateTime signedUpAt;
    }
}
