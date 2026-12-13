package com.pune.crowdprediction.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PlaceForm {

    private Long placeId;

    @NotBlank(message = "Place name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Category is required")
    @Size(max = 100)
    private String category;

    @NotBlank(message = "Broad category is required")
    @Size(max = 100)
    private String broadCategory = "Heritage / Historical";

    @NotBlank(message = "Dataset region is required")
    @Size(max = 100)
    private String datasetRegion = "Pune City";

    @NotBlank(message = "Location is required")
    @Size(max = 200)
    private String location;

    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    @NotNull(message = "Threshold capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer appThresholdCapacity = 100;

    @Size(max = 350)
    private String transportDistance;

    @Size(max = 150)
    private String openingTimings;

    @Size(max = 150)
    private String entryFeeCost;

    private Double minimumFeeInr = 0.0;

    @Size(max = 1000)
    private String highlights;

    @Size(max = 150)
    private String bestSeason;

    @Size(max = 200)
    private String peakCrowdInfo;

    @Size(max = 120)
    private String idealDuration;

    private Double durationMinHours = 1.0;

    private Double durationMaxHours = 2.0;

    @Size(max = 250)
    private String suitableFor;

    private Boolean weekendPeak = Boolean.TRUE;

    @Size(max = 120)
    private String seasonGroup = "Winter / Pleasant Season";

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
