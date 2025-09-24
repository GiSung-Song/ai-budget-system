package com.budget.ai.batch.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dead Letter Retry 배치 Result DTO
 */
@Schema(description = "Dead Letter Retry 배치 Result DTO")
public record DeadLetterResult(
        @Schema(description = "JOB 처리 결과 DTO")
        Object result,

        @Schema(description = "배치 실패 식별자 ID")
        Long deadLetterId
) {
}