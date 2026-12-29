
package com.example.findmentor.backend.report;

import com.example.findmentor.backend.ad.Ad;
import com.example.findmentor.backend.ad.AdRepository;
import com.example.findmentor.backend.common.exception.ReportAlreadyExistsException;
import com.example.findmentor.backend.common.exception.ResourceNotFoundException;
import com.example.findmentor.backend.report.dto.CreateReportRequest;
import com.example.findmentor.backend.report.dto.ReportResponse;
import com.example.findmentor.backend.user.User;
import com.example.findmentor.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdReportServiceTest {

    private AdReportRepository reportRepository;
    private UserRepository userRepository;
    private AdRepository adRepository;

    private AdReportService reportService;

    private User reporter;
    private Ad ad;
    private AdReport report;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        reportRepository = mock(AdReportRepository.class);
        userRepository = mock(UserRepository.class);
        adRepository = mock(AdRepository.class);

        reportService = new AdReportService(
                reportRepository,
                userRepository,
                adRepository
        );

        reporter = mock(User.class);
        ad = mock(Ad.class);
        report = mock(AdReport.class);

        authentication = new UsernamePasswordAuthenticationToken(
                "marko@example.com",
                "password"
        );

        when(reporter.getId()).thenReturn(1L);
        when(reporter.getFirstName()).thenReturn("Marko");
        when(reporter.getLastName()).thenReturn("Markovic");

        when(ad.getId()).thenReturn(10L);
        when(ad.getTitle()).thenReturn("Java programming");

        when(report.getId()).thenReturn(100L);
        when(report.getReason()).thenReturn("Inappropriate content");
        when(report.getStatus()).thenReturn(ReportStatus.PENDING);
        when(report.getReporter()).thenReturn(reporter);
        when(report.getAd()).thenReturn(ad);
    }

    private CreateReportRequest createRequest(String reason) {
        CreateReportRequest request = new CreateReportRequest();
        request.setReason(reason);
        return request;
    }

    @Test
    void createReportShouldSaveReport() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reporter));

        when(adRepository.findById(10L))
                .thenReturn(Optional.of(ad));

        when(reportRepository.existsByReporter_IdAndAd_Id(1L, 10L))
                .thenReturn(false);

        when(reportRepository.save(any(AdReport.class)))
                .thenReturn(report);

        ReportResponse response = reportService.createReport(
                10L,
                createRequest("  Inappropriate content  "),
                authentication
        );

        assertNotNull(response);

        verify(reportRepository).save(any(AdReport.class));
    }

    @Test
    void createReportShouldTrimReason() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reporter));

        when(adRepository.findById(10L))
                .thenReturn(Optional.of(ad));

        when(reportRepository.existsByReporter_IdAndAd_Id(1L, 10L))
                .thenReturn(false);

        when(reportRepository.save(any(AdReport.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        reportService.createReport(
                10L,
                createRequest("  Inappropriate content  "),
                authentication
        );

        verify(reportRepository).save(argThat(savedReport ->
                savedReport.getReason().equals("Inappropriate content")
        ));
    }

    @Test
    void createReportShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reportService.createReport(
                        10L,
                        createRequest("Inappropriate content"),
                        authentication
                )
        );

        verify(reportRepository, never()).save(any());
    }

    @Test
    void createReportShouldThrowWhenAdNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reporter));

        when(adRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reportService.createReport(
                        10L,
                        createRequest("Inappropriate content"),
                        authentication
                )
        );

        verify(reportRepository, never()).save(any());
    }

    @Test
    void createReportShouldThrowWhenReportAlreadyExists() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reporter));

        when(adRepository.findById(10L))
                .thenReturn(Optional.of(ad));

        when(reportRepository.existsByReporter_IdAndAd_Id(1L, 10L))
                .thenReturn(true);

        assertThrows(
                ReportAlreadyExistsException.class,
                () -> reportService.createReport(
                        10L,
                        createRequest("Inappropriate content"),
                        authentication
                )
        );

        verify(reportRepository, never()).save(any());
    }

    @Test
    void getMyReportsShouldReturnReports() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reporter));

        when(reportRepository.findByReporter_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(report));

        List<ReportResponse> result =
                reportService.getMyReports(authentication);

        assertEquals(1, result.size());
    }

    @Test
    void getMyReportsShouldReturnEmptyList() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.of(reporter));

        when(reportRepository.findByReporter_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        List<ReportResponse> result =
                reportService.getMyReports(authentication);

        assertTrue(result.isEmpty());
    }

    @Test
    void getMyReportsShouldThrowWhenUserNotFound() {
        when(userRepository.findByEmailIgnoreCase("marko@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reportService.getMyReports(authentication)
        );
    }

    @Test
    void getAllReportsShouldReturnReports() {
        when(reportRepository.findAll())
                .thenReturn(List.of(report));

        List<ReportResponse> result = reportService.getAllReports();

        assertEquals(1, result.size());
    }

    @Test
    void getAllReportsShouldReturnEmptyList() {
        when(reportRepository.findAll())
                .thenReturn(List.of());

        List<ReportResponse> result = reportService.getAllReports();

        assertTrue(result.isEmpty());
    }

    @Test
    void updateReportStatusShouldUpdateStatus() {
        when(reportRepository.findById(100L))
                .thenReturn(Optional.of(report));

        when(reportRepository.save(report))
                .thenReturn(report);

        ReportResponse response = reportService.updateReportStatus(
                100L,
                ReportStatus.RESOLVED
        );

        assertNotNull(response);

        verify(report).setStatus(ReportStatus.RESOLVED);
        verify(report).setResolvedAt(any());
        verify(reportRepository).save(report);
    }

    @Test
    void updateReportStatusShouldThrowWhenReportNotFound() {
        when(reportRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> reportService.updateReportStatus(
                        100L,
                        ReportStatus.RESOLVED
                )
        );

        verify(reportRepository, never()).save(any());
    }

    @Test
    void updateReportStatusShouldThrowWhenNewStatusIsPending() {
        when(reportRepository.findById(100L))
                .thenReturn(Optional.of(report));

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.updateReportStatus(
                        100L,
                        ReportStatus.PENDING
                )
        );

        verify(reportRepository, never()).save(any());
    }
}
