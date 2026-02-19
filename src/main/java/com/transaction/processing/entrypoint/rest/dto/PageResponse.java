package com.transaction.processing.entrypoint.rest.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Paginated response wrapper")
public record PageResponse<T>(
        @Schema(description = "Current page content")
        List<T> content,
        @Schema(description = "Current page index (0-based)", example = "0")
        int page,
        @Schema(description = "Current page size", example = "20")
        int size,
        @Schema(description = "Total number of elements", example = "45")
        long totalElements,
        @Schema(description = "Total number of pages", example = "3")
        int totalPages,
        @Schema(description = "Whether this is the first page", example = "true")
        boolean first,
        @Schema(description = "Whether this is the last page", example = "false")
        boolean last) {
}
