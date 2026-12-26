package com.example.findmentor.backend.report;

import com.example.findmentor.backend.ad.Ad;
import com.example.findmentor.backend.ad.AdRepository;
import com.example.findmentor.backend.common.exception.ReportAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.report.dto.CreateReportRequest;
import com.example.findmentor.backend.report.dto.ReportResponse;
import com.example.findmentor.backend.user.User;

import com.example.findmentor.backend.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdReportService {

    private final AdReportRepository reportRepository;
    private final UserRepository userRepository;
    private final AdRepository adRepository;

    public AdReportService(
            AdReportRepository reportRepository,
            UserRepository userRepository,
            AdRepository adRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.adRepository = adRepository;
    }

    @Transactional
    public ReportResponse createReport(
            Long adId,
            CreateReportRequest request,
            Authentication authentication) {

        User reporter = getAuthenticatedUser(authentication);

        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ad with id " + adId + " not found"
                ));

        if (reportRepository.existsByReporter_IdAndAd_Id(
                reporter.getId(), adId)) {
            throw new ReportAlreadyExistsException(
                    "You have already reported this ad"
            );
        }

        AdReport report = new AdReport();
        report.setReason(request.getReason().trim());
        report.setStatus(ReportStatus.PENDING);
        report.setCreatedAt(LocalDateTime.now());
        report.setReporter(reporter);
        report.setAd(ad);

        return mapToResponse(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getMyReports(Authentication authentication) {

        User reporter = getAuthenticatedUser(authentication);

        return reportRepository
                .findByReporter_IdOrderByCreatedAtDesc(reporter.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private User getAuthenticatedUser(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));
    }

    private ReportResponse mapToResponse(AdReport report) {
        User reporter = report.getReporter();
        Ad ad = report.getAd();

        return new ReportResponse(
                report.getId(),
                report.getReason(),
                report.getStatus(),
                report.getCreatedAt(),
                report.getResolvedAt(),
                reporter.getId(),
                reporter.getFirstName(),
                reporter.getLastName(),
                ad.getId(),
                ad.getTitle()
        );
    }
    @Transactional(readOnly = true)
    public List<ReportResponse> getAllReports() {

        return reportRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional
    public ReportResponse updateReportStatus(Long reportId, ReportStatus newStatus) {

        AdReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Report with id " + reportId + " not found"
                ));

        if (newStatus == ReportStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Report cannot be changed back to PENDING"
            );
        }

        report.setStatus(newStatus);
        report.setResolvedAt(LocalDateTime.now());

        return mapToResponse(reportRepository.save(report));
    }
}