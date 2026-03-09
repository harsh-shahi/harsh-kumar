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
public class EventListResponse {
    
    private Integer page;
    private Integer limit;
    private Long total;
    private List<EventItem> items;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EventItem {
        private String eventId;
        private String title;
        private LocalDateTime startTime;
        private Integer requiredVolunteers;
        private Integer spotsFilled;
        private String status;
        private List<String> tags;
    }
}
