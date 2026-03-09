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
public class NotificationListResponse {
    
    private List<NotificationItem> items;
    private Integer page;
    private Integer limit;
    private Long total;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NotificationItem {
        private String notificationId;
        private String type;
        private String title;
        private String message;
        private ResourceInfo resource;
        private Boolean read;
        private LocalDateTime createdAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ResourceInfo {
        private String eventId;
        private String participationId;
    }
}
