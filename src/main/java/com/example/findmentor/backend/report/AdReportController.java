
package com.example.findmentor.backend.report;

import com.example.findmentor.backend.report.dto.CreateReportRequest;
import com.example.findmentor.backend.report.dto.ReportResponse;
import com.example.findmentor.backend.report.dto.UpdateReportStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Ad Reports", description = "Endpoints for reporting ads and managing reports")
public class AdReportController {

    private final AdReportService reportService;

    public AdReportController(AdReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "Report an ad", description = "Submits a report for a specific ad.")
    @PostMapping("/api/ads/{adId}/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse createReport(
            @PathVariable Long adId,
            @Valid @RequestBody CreateReportRequest request,
            Authentication authentication
    ) {
        return reportService.createReport(adId, request, authentication);
    }

    @Operation(summary = "Get my reports", description = "Returns all reports submitted by the authenticated user.")
    @GetMapping("/api/reports/me")
    public List<ReportResponse> getMyReports(Authentication authentication) {
        return reportService.getMyReports(authentication);
    }

    @Operation(summary = "Get all reports", description = "Returns all submitted reports. Requires administrator privileges.")
    @GetMapping("/api/admin/reports")
    public List<ReportResponse> getAllReports() {
        return reportService.getAllReports();
    }

    @Operation(summary = "Update report status", description = "Updates the status of a report. Requires administrator privileges.")
    @PutMapping("/api/admin/reports/{reportId}/status")
    public ReportResponse updateReportStatus(
            @PathVariable Long reportId,
            @Valid @RequestBody UpdateReportStatusRequest request
    ) {
        return reportService.updateReportStatus(reportId, request.getStatus());
    }
}
