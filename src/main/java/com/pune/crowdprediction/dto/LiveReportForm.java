package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.ParkingStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class LiveReportForm {

    @NotNull(message = "Crowd level is required")
    private CrowdLevel crowdLevel;

    @NotNull(message = "Parking status is required")
    private ParkingStatus parkingStatus;

    @Min(value = 0, message = "Wait time cannot be negative")
    @Max(value = 300, message = "Wait time seems unusually high (max 300 mins)")
    private Integer waitTimeMinutes;

    @Size(max = 500, message = "Comment must be under 500 characters")
    private String comment;

    private Double userLat;
    private Double userLng;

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

    public Double getUserLat() {
        return userLat;
    }

    public void setUserLat(Double userLat) {
        this.userLat = userLat;
    }

    public Double getUserLng() {
        return userLng;
    }

    public void setUserLng(Double userLng) {
        this.userLng = userLng;
    }
}
