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
public class SignupRequest {

    @Builder.Default
    private Boolean allowWaitlist = true;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CancelSignupRequest {
        @NotBlank(message = "Cancellation reason is required")
        private String cancelReason;
    }
}
