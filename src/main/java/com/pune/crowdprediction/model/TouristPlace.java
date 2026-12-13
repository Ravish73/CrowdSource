package com.pune.crowdprediction.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "tourist_places", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tourist_places_name", columnNames = "name")
})
public class TouristPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "place_id")
    private Long placeId;

    @NotBlank(message = "Destination name is required")
    @Size(max = 150)
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @NotBlank
    @Size(max = 100)
    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @NotBlank
    @Size(max = 100)
    @Column(name = "broad_category", nullable = false, length = 100)
    private String broadCategory;

    @NotBlank
    @Size(max = 100)
    @Column(name = "dataset_region", nullable = false, length = 100)
    private String datasetRegion;

    @NotBlank
    @Size(max = 200)
    @Column(name = "location", nullable = false, length = 200)
    private String location;

    @NotNull
    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @NotNull
    @Column(name = "longitude", nullable = false)
    private Double longitude;

    @NotNull
    @Min(1)
    @Column(name = "app_threshold_capacity", nullable = false)
    private Integer appThresholdCapacity = 100;

    @Size(max = 350)
    @Column(name = "transport_distance", length = 350)
    private String transportDistance;

    @Size(max = 150)
    @Column(name = "opening_timings", length = 150)
    private String openingTimings;

    @Size(max = 150)
    @Column(name = "entry_fee_cost", length = 150)
    private String entryFeeCost;

    @Column(name = "minimum_fee_inr")
    private Double minimumFeeInr = 0.0;

    @Size(max = 1000)
    @Column(name = "highlights", length = 1000)
    private String highlights;

    @Size(max = 150)
    @Column(name = "best_season", length = 150)
    private String bestSeason;

    @Size(max = 200)
    @Column(name = "peak_crowd_info", length = 200)
    private String peakCrowdInfo;

    @Size(max = 120)
    @Column(name = "ideal_duration", length = 120)
    private String idealDuration;

    @Column(name = "duration_min_hours")
    private Double durationMinHours = 1.0;

    @Column(name = "duration_max_hours")
    private Double durationMaxHours = 2.0;

    @Size(max = 250)
    @Column(name = "suitable_for", length = 250)
    private String suitableFor;

    @NotNull
    @Column(name = "weekend_peak", nullable = false)
    private Boolean weekendPeak = Boolean.TRUE;

    @Size(max = 120)
    @Column(name = "season_group", length = 120)
    private String seasonGroup;

    public TouristPlace() {
    }

    public Long getPlaceId() {
        return placeId;
    }

    public void setPlaceId(Long placeId) {
        this.placeId = placeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBroadCategory() {
        return broadCategory;
    }

    public void setBroadCategory(String broadCategory) {
        this.broadCategory = broadCategory;
    }

    public String getDatasetRegion() {
        return datasetRegion;
    }

    public void setDatasetRegion(String datasetRegion) {
        this.datasetRegion = datasetRegion;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Integer getAppThresholdCapacity() {
        return appThresholdCapacity;
    }

    public void setAppThresholdCapacity(Integer appThresholdCapacity) {
        this.appThresholdCapacity = appThresholdCapacity;
    }

    public String getTransportDistance() {
        return transportDistance;
    }

    public void setTransportDistance(String transportDistance) {
        this.transportDistance = transportDistance;
    }

    public String getOpeningTimings() {
        return openingTimings;
    }

    public void setOpeningTimings(String openingTimings) {
        this.openingTimings = openingTimings;
    }

    public String getEntryFeeCost() {
        return entryFeeCost;
    }

    public void setEntryFeeCost(String entryFeeCost) {
        this.entryFeeCost = entryFeeCost;
    }

    public Double getMinimumFeeInr() {
        return minimumFeeInr;
    }

    public void setMinimumFeeInr(Double minimumFeeInr) {
        this.minimumFeeInr = minimumFeeInr;
    }

    public String getHighlights() {
        return highlights;
    }

    public void setHighlights(String highlights) {
        this.highlights = highlights;
    }

    public String getBestSeason() {
        return bestSeason;
    }

    public void setBestSeason(String bestSeason) {
        this.bestSeason = bestSeason;
    }

    public String getPeakCrowdInfo() {
        return peakCrowdInfo;
    }

    public void setPeakCrowdInfo(String peakCrowdInfo) {
        this.peakCrowdInfo = peakCrowdInfo;
    }

    public String getIdealDuration() {
        return idealDuration;
    }

    public void setIdealDuration(String idealDuration) {
        this.idealDuration = idealDuration;
    }

    public Double getDurationMinHours() {
        return durationMinHours;
    }

    public void setDurationMinHours(Double durationMinHours) {
        this.durationMinHours = durationMinHours;
    }

    public Double getDurationMaxHours() {
        return durationMaxHours;
    }

    public void setDurationMaxHours(Double durationMaxHours) {
        this.durationMaxHours = durationMaxHours;
    }

    public String getSuitableFor() {
        return suitableFor;
    }

    public void setSuitableFor(String suitableFor) {
        this.suitableFor = suitableFor;
    }

    public Boolean getWeekendPeak() {
        return weekendPeak;
    }

    public void setWeekendPeak(Boolean weekendPeak) {
        this.weekendPeak = weekendPeak;
    }

    public String getSeasonGroup() {
        return seasonGroup;
    }

    public void setSeasonGroup(String seasonGroup) {
        this.seasonGroup = seasonGroup;
    }
}
