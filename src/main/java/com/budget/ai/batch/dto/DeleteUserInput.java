package com.budget.ai.batch.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 배치용 사용자 ID DTO
 */
@Schema(description = "배치용 사용자 ID DTO")
public record DeleteUserInput(
        @Schema(description = "사용자 식별자 ID")
        Long userId
) {
}
