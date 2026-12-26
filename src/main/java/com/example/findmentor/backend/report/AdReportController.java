package com.example.findmentor.backend.report;

import com.example.findmentor.backend.report.dto.CreateReportRequest;
import com.example.findmentor.backend.report.dto.ReportResponse;
import com.example.findmentor.backend.report.dto.UpdateReportStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AdReportController {

    private final AdReportService reportService;

    public AdReportController(AdReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/api/ads/{adId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse createReport(
            @PathVariable Long adId,
            @Valid @RequestBody CreateReportRequest request,
            Authentication authentication) {

        return reportService.createReport(adId, request, authentication);
    }

    @GetMapping("/api/reports/me")
    public List<ReportResponse> getMyReports(Authentication authentication) {
        return reportService.getMyReports(authentication);
    }

    @GetMapping("/api/admin/reports")
    public List<ReportResponse> getAllReports() {
        return reportService.getAllReports();
    }

    @PutMapping("/api/admin/reports/{reportId}/status")
    public ReportResponse updateReportStatus(
            @PathVariable Long reportId,
            @Valid @RequestBody UpdateReportStatusRequest request) {

        return reportService.updateReportStatus(reportId, request.getStatus());
    }
}