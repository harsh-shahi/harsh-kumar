package com.example.eventservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParticipationHistoryResponse {
    
    private Integer page;
    private Integer limit;
    private Long total;
    private List<ParticipationItem> items;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ParticipationItem {
        private String participationId;
        private String eventId;
        private String eventTitle;
        private String date;
        private String status;
        private String rolePlayed;
    }
}
