package com.budget.ai.batch.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 배치 실패 시 수동 재실행 DTO
 */
@Schema(description = "배치 실패 시 수동 재실행 DTO")
public record DeadLetterItem(
        @Schema(description = "배치 실패 식별자 ID")
        Long id,

        @Schema(description = "JOB 단위 Dead Letter 데이터")
        Object input,

        @Schema(description = "JOB 이름")
        String jobName
) {
}
