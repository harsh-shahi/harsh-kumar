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
public class PaginatedResponse<T> {
    private Integer page;
    private Integer limit;
    private Long total;
    private Integer totalPages;
    private List<T> items;
    private Boolean hasNext;
    private Boolean hasPrevious;
}
