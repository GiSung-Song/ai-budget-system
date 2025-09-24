package com.budget.ai.report;

import com.budget.ai.batch.dto.CategoryComparisonResult;
import com.budget.ai.logging.aop.OperationLog;
import com.budget.ai.report.dto.response.NotificationInfoDto;
import com.budget.ai.report.dto.response.NotificationResponse;
import com.budget.ai.report.dto.response.ReportResponse;
import com.budget.ai.response.CustomException;
import com.budget.ai.response.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 리포트 조회 Service
 */
@Service
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    /**
     * 리포트 알림 목록 조회
     * @param userId 로그인한 사용자 ID
     * @return 알림 목록
     */
    @Transactional(readOnly = true)
    @OperationLog(eventName = "리포트 알림 목록 조회")
    public NotificationResponse getNotificationList(Long userId) {
        List<NotificationInfoDto> notificationDtoList = Optional.ofNullable(reportRepository.findAllNotificationByUserId(userId))
                .orElse(Collections.emptyList());

        List<NotificationResponse.NotificationInfo> notificationInfoList = notificationDtoList.stream()
                .map(dto -> new NotificationResponse.NotificationInfo(dto.reportId(), dto.notificationMessage()))
                .toList();

        return new NotificationResponse(notificationInfoList);
    }

    /**
     * 리포트 상세 조회
     * @param userId   로그인한 사용자 ID
     * @param reportId 리포트 ID
     * @return 리포트 상세
     */
    @Transactional(readOnly = true)
    @OperationLog(eventName = "리포트 상세 조회")
    public ReportResponse getReport(Long userId, Long reportId) {
        String reportMessage = reportRepository.findReportMessageByIdAndUserId(reportId, userId)
                .orElseThrow(() -> new CustomException(ErrorCode.REPORT_NOT_FOUND));

        return new ReportResponse(reportMessage);
    }

    public void saveOrUpdateReports(List<? extends CategoryComparisonResult> results) {
        if (results.isEmpty()) return;

        List<Report> existsReports = reportRepository.findByUserIdInAndReportMonthIn(
                results.stream().map(CategoryComparisonResult::userId).toList(),
                results.stream().map(CategoryComparisonResult::yearMonth).toList()
        );

        Map<String, Report> existsMap = existsReports.stream()
                .collect(Collectors.toMap(
                        r -> r.getUserId() + "_" + r.getReportMonth(),
                        Function.identity()
                ));

        List<Report> newReports = new ArrayList<>();

        for (CategoryComparisonResult dto : results) {
            String key = dto.userId() + "_" + dto.yearMonth();

            if (existsMap.containsKey(key)) {
                Report existReport = existsMap.get(key);

                existReport.updateReportMessage(dto.reportMessage());
            } else {
                newReports.add(Report.builder()
                        .userId(dto.userId())
                        .reportMonth(dto.yearMonth())
                        .reportMessage(dto.reportMessage())
                        .notificationMessage(dto.notificationMessage())
                        .build());
            }
        }

        if (!newReports.isEmpty()) {
            reportRepository.saveAll(newReports);
        }
    }
}