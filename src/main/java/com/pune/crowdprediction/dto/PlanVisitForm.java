package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.TimeSlot;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class PlanVisitForm {

    @NotNull(message = "Please select a tourist place")
    private Long placeId;

    @NotNull(message = "Please choose a visit date")
    @FutureOrPresent(message = "Visit date must be today or a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate visitDate;

    @NotNull(message = "Please choose a time slot")
    private TimeSlot timeSlot = TimeSlot.MORNING;

    @NotNull(message = "Group size is required")
    @Min(value = 1, message = "Group size must be at least 1")
    @Max(value = 100, message = "Group size cannot exceed 100")
    private Integer groupSize = 1;

    public Long getPlaceId() {
        return placeId;
    }

    public void setPlaceId(Long placeId) {
        this.placeId = placeId;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
    }

    public Integer getGroupSize() {
        return groupSize;
    }

    public void setGroupSize(Integer groupSize) {
        this.groupSize = groupSize;
    }
}
