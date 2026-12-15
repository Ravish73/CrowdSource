package com.pune.crowdprediction.service;

import com.pune.crowdprediction.dto.LiveCrowdSummary;
import com.pune.crowdprediction.dto.LiveReportForm;
import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.CrowdReportPhoto;
import com.pune.crowdprediction.model.LiveCrowdReport;
import com.pune.crowdprediction.model.TouristPlace;
import com.pune.crowdprediction.model.User;
import com.pune.crowdprediction.repository.CrowdReportPhotoRepository;
import com.pune.crowdprediction.repository.LiveCrowdReportRepository;
import com.pune.crowdprediction.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
public class LiveCrowdService {

    private static final int LIVE_WINDOW_HOURS = 3;

    private final LiveCrowdReportRepository reportRepository;
    private final CrowdReportPhotoRepository photoRepository;
    private final TouristPlaceService placeService;
    private final FileStorageService fileStorageService;

    public LiveCrowdService(LiveCrowdReportRepository reportRepository,
                            CrowdReportPhotoRepository photoRepository,
                            TouristPlaceService placeService,
                            FileStorageService fileStorageService) {
        this.reportRepository = reportRepository;
        this.photoRepository = photoRepository;
        this.placeService = placeService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public LiveCrowdReport submitReport(User user, Long placeId, LiveReportForm form, MultipartFile photo) {
        TouristPlace place = placeService.findByIdOrThrow(placeId);
        FileStorageService.ValidatedPhoto validatedPhoto = fileStorageService.validateAndReadPhoto(photo);

        boolean verifiedOnSite = GeoUtils.isWithinRadiusKm(
                place.getLatitude(),
                place.getLongitude(),
                form.getUserLat(),
                form.getUserLng(),
                GeoUtils.ON_SITE_RADIUS_KM
        );

        LiveCrowdReport report = new LiveCrowdReport();
        report.setUser(user);
        report.setPlace(place);
        report.setCrowdLevel(form.getCrowdLevel());
        report.setParkingStatus(form.getParkingStatus());
        report.setWaitTimeMinutes(form.getWaitTimeMinutes());
        report.setComment(form.getComment() != null && !form.getComment().isBlank()
                ? form.getComment().trim() : null);
        report.setIsVerifiedOnSite(verifiedOnSite);
        report.setReportedAt(LocalDateTime.now());

        LiveCrowdReport saved = reportRepository.save(report);
        if (validatedPhoto != null) {
            photoRepository.save(new CrowdReportPhoto(saved, validatedPhoto.contentType(), validatedPhoto.data()));
            saved.setPhotoUrl("/reports/" + saved.getReportId() + "/photo");
            saved = reportRepository.save(saved);
        }
        return saved;
    }

    public LiveCrowdSummary getLiveSummary(Long placeId) {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(LIVE_WINDOW_HOURS);
        List<LiveCrowdReport> reports = reportRepository.findRecentReportsByPlaceId(placeId, cutoff);
        resolvePhotoAvailability(reports);

        LiveCrowdSummary summary = new LiveCrowdSummary();
        summary.setRecentReports(reports);

        if (reports.isEmpty()) {
            summary.setLiveScore(0);
            summary.setLiveCrowdLevel(CrowdLevel.LOW);
            summary.setVerifiedCount(0);
            return summary;
        }

        double weightedSum = 0.0;
        double totalWeight = 0.0;
        int waitSum = 0;
        int waitCount = 0;
        long verifiedCount = 0;

        for (LiveCrowdReport report : reports) {
            boolean verified = Boolean.TRUE.equals(report.getIsVerifiedOnSite());
            double weight = verified ? 1.5 : 1.0;
            weightedSum += report.getCrowdLevel().getRepresentativeScore() * weight;
            totalWeight += weight;

            if (verified) {
                verifiedCount++;
            }
            if (report.getWaitTimeMinutes() != null) {
                waitSum += report.getWaitTimeMinutes();
                waitCount++;
            }
        }

        int liveScore = (int) Math.min(100, Math.max(0, Math.round(weightedSum / totalWeight)));
        summary.setLiveScore(liveScore);
        summary.setLiveCrowdLevel(CrowdLevel.fromScore(liveScore));
        summary.setLatestParkingStatus(reports.get(0).getParkingStatus());
        summary.setAverageWaitMinutes(waitCount > 0 ? Math.round((float) waitSum / waitCount) : null);
        summary.setVerifiedCount(verifiedCount);

        return summary;
    }

    public List<LiveCrowdReport> findAllReportsForModeration() {
        List<LiveCrowdReport> reports = reportRepository.findAllWithUserAndPlaceOrderByReportedAtDesc();
        resolvePhotoAvailability(reports);
        return reports;
    }

    private void resolvePhotoAvailability(List<LiveCrowdReport> reports) {
        if (reports == null || reports.isEmpty()) {
            return;
        }
        List<Long> dbPhotoReportIds = reports.stream()
                .filter(r -> r.getPhotoUrl() != null && r.getPhotoUrl().startsWith("/reports/"))
                .map(LiveCrowdReport::getReportId)
                .toList();

        Set<Long> existingDbPhotoIds = dbPhotoReportIds.isEmpty()
                ? Collections.emptySet()
                : photoRepository.findExistingReportIds(dbPhotoReportIds);

        for (LiveCrowdReport report : reports) {
            String photoUrl = report.getPhotoUrl();
            if (photoUrl == null || photoUrl.isBlank()) {
                report.applyResolvedPhotoUrl(null);
            } else if (photoUrl.startsWith("/reports/")) {
                report.applyResolvedPhotoUrl(
                        existingDbPhotoIds.contains(report.getReportId()) ? photoUrl : null);
            } else if (photoUrl.startsWith("/uploads/crowd-reports/") || photoUrl.startsWith("uploads/crowd-reports/")) {
                report.applyResolvedPhotoUrl(fileStorageService.resolveLegacyLocalPhotoUrl(photoUrl));
            } else {
                report.applyResolvedPhotoUrl(photoUrl);
            }
        }
    }

    @Transactional
    public void deleteReport(Long reportId) {
        reportRepository.findById(reportId).ifPresent(report -> {
            photoRepository.deleteById(reportId);
            reportRepository.delete(report);
        });
    }

    @Transactional
    public void deleteReportPhotoOnly(Long reportId) {
        reportRepository.findById(reportId).ifPresent(report -> {
            photoRepository.deleteById(reportId);
            report.setPhotoUrl(null);
            reportRepository.save(report);
        });
    }
}
