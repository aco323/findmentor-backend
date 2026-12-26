package com.example.findmentor.backend.report.dto;

import com.example.findmentor.backend.report.ReportStatus;

import java.time.LocalDateTime;

public class ReportResponse {

    private Long id;
    private String reason;
    private ReportStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;

    private Long reporterId;
    private String reporterFirstName;
    private String reporterLastName;

    private Long adId;
    private String adTitle;

    public ReportResponse(
            Long id,
            String reason,
            ReportStatus status,
            LocalDateTime createdAt,
            LocalDateTime resolvedAt,
            Long reporterId,
            String reporterFirstName,
            String reporterLastName,
            Long adId,
            String adTitle) {

        this.id = id;
        this.reason = reason;
        this.status = status;
        this.createdAt = createdAt;
        this.resolvedAt = resolvedAt;
        this.reporterId = reporterId;
        this.reporterFirstName = reporterFirstName;
        this.reporterLastName = reporterLastName;
        this.adId = adId;
        this.adTitle = adTitle;
    }

    public Long getId() {
        return id;
    }

    public String getReason() {
        return reason;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public String getReporterFirstName() {
        return reporterFirstName;
    }

    public String getReporterLastName() {
        return reporterLastName;
    }

    public Long getAdId() {
        return adId;
    }

    public String getAdTitle() {
        return adTitle;
    }
}