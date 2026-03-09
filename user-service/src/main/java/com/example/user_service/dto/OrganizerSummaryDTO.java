package com.example.user_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrganizerSummaryDTO {
    private Integer activeEvents;
    private Integer totalVolunteersSignedUp;
    private java.util.List<RecentSignupDTO> recentSignups;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentSignupDTO {
        private String volunteerId;
        private String volunteerName;
        private String eventId;
        private String eventTitle;
        private String signupDate;
        private String status;
    }
}
