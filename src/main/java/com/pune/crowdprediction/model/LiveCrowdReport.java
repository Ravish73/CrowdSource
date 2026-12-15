package com.pune.crowdprediction.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "live_crowd_reports")
public class LiveCrowdReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long reportId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private TouristPlace place;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "crowd_level", nullable = false, length = 20)
    private CrowdLevel crowdLevel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "parking_status", nullable = false, length = 20)
    private ParkingStatus parkingStatus;

    @Min(0)
    @Column(name = "wait_time_minutes")
    private Integer waitTimeMinutes;

    @Size(max = 500)
    @Column(name = "comment", length = 500)
    private String comment;

    @Size(max = 300)
    @Column(name = "photo_url", length = 300)
    private String photoUrl;

    @Column(name = "is_verified_on_site", nullable = false)
    private Boolean isVerifiedOnSite = Boolean.FALSE;

    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt;

    @Transient
    private String resolvedPhotoUrl;

    @Transient
    private boolean photoResolved;

    @PrePersist
    protected void onCreate() {
        if (this.reportedAt == null) {
            this.reportedAt = LocalDateTime.now();
        }
    }

    public LiveCrowdReport() {
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public TouristPlace getPlace() {
        return place;
    }

    public void setPlace(TouristPlace place) {
        this.place = place;
    }

    public CrowdLevel getCrowdLevel() {
        return crowdLevel;
    }

    public void setCrowdLevel(CrowdLevel crowdLevel) {
        this.crowdLevel = crowdLevel;
    }

    public ParkingStatus getParkingStatus() {
        return parkingStatus;
    }

    public void setParkingStatus(ParkingStatus parkingStatus) {
        this.parkingStatus = parkingStatus;
    }

    public Integer getWaitTimeMinutes() {
        return waitTimeMinutes;
    }

    public void setWaitTimeMinutes(Integer waitTimeMinutes) {
        this.waitTimeMinutes = waitTimeMinutes;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getDisplayPhotoUrl() {
        return photoResolved ? resolvedPhotoUrl : photoUrl;
    }

    public void applyResolvedPhotoUrl(String resolvedPhotoUrl) {
        this.resolvedPhotoUrl = resolvedPhotoUrl;
        this.photoResolved = true;
    }

    public Boolean getIsVerifiedOnSite() {
        return isVerifiedOnSite;
    }

    public void setIsVerifiedOnSite(Boolean isVerifiedOnSite) {
        this.isVerifiedOnSite = isVerifiedOnSite;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }
}
