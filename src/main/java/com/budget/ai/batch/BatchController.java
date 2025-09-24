package com.budget.ai.batch;

import com.budget.ai.batch.dto.BatchFlagDto;
import com.budget.ai.response.SuccessResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 배치 관련 Controller
 * <p>
 *     리포트 배치, 회원 삭제 배치 수동 실행 및 재실행 기능 포함
 * </p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/batch")
public class BatchController {
    private final BatchService batchService;

    @Operation(summary = "리포트 배치 수동 실행", description = "리포트 배치를 수동으로 실행합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "리포트 배치 성공"),
            @ApiResponse(responseCode = "401", description = "로그인 필요"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
    })
    @PostMapping("/run-report-batch")
    public ResponseEntity<SuccessResponse<Void>> runReportBatch() {
        batchService.runReportBatchJob();

        return ResponseEntity.ok(SuccessResponse.of());
    }

    @Operation(summary = "배치 실패 건 수동 재실행", description = "실패한 배치를 수동 재실행합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "재실행 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 배치 Job 유형"),
            @ApiResponse(responseCode = "401", description = "로그인 필요"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
    })
    @PostMapping("/run-dead-letter-batch")
    public ResponseEntity<SuccessResponse<Void>> runDeadLetterBatch(
            @Valid @RequestBody BatchFlagDto batchFlagDto
    ) {
        batchService.runDeadLetterBatchJob(batchFlagDto);

        return ResponseEntity.ok(SuccessResponse.of());
    }

    @Operation(summary = "회원 탈퇴 배치 수동 실행", description = "회원 탈퇴 배치를 수동으로 실행합니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "리포트 배치 성공"),
            @ApiResponse(responseCode = "401", description = "로그인 필요"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
    })
    @PostMapping("/run-delete-user-batch")
    public ResponseEntity<SuccessResponse<Void>> runDeleteUserBatch() {
        batchService.runDeleteUserBatchJob();

        return ResponseEntity.ok(SuccessResponse.of());
    }
}
