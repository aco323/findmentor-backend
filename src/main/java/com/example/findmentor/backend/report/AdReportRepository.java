package com.example.findmentor.backend.report;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdReportRepository extends JpaRepository<AdReport, Long> {

    boolean existsByReporter_IdAndAd_Id(Long reporterId, Long adId);

    List<AdReport> findByReporter_IdOrderByCreatedAtDesc(Long reporterId);

    List<AdReport> findByStatusOrderByCreatedAtDesc(ReportStatus status);
}