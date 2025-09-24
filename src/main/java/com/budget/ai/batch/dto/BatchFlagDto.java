package com.budget.ai.batch.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 배치 실패 JOB 재실행 Request DTO
 */
@Schema(description = "배치 실패 JOB 재실행 Request DTO")
public record BatchFlagDto(
        @Schema(description = "배치 Job 유형")
        JobType jobType
) {
    public enum JobType {
        REPORT, DELETE_USER
    }
}
