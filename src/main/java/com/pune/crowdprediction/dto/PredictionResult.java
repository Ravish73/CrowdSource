package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.TouristPlace;

import java.time.LocalDate;

public class PredictionResult {
    private TouristPlace place;
    private LocalDate visitDate;
    private int plannedVisitors;
    private long activeTripPlansCount;
    private int morningVisitors;
    private int afternoonVisitors;
    private int eveningVisitors;
    private double demandRatio;
    private double calendarSurgeFactor;
    private String calendarFactorReason;
    private int futureCrowdScore;
    private CrowdLevel crowdLevel;
    private boolean holidayMatch;
    private String holidayName;
    private boolean peakSeasonMatch;

    public TouristPlace getPlace() {
        return place;
    }

    public void setPlace(TouristPlace place) {
        this.place = place;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    public int getPlannedVisitors() {
        return plannedVisitors;
    }

    public void setPlannedVisitors(int plannedVisitors) {
        this.plannedVisitors = plannedVisitors;
    }

    public long getActiveTripPlansCount() {
        return activeTripPlansCount;
    }

    public void setActiveTripPlansCount(long activeTripPlansCount) {
        this.activeTripPlansCount = activeTripPlansCount;
    }

    public int getMorningVisitors() {
        return morningVisitors;
    }

    public void setMorningVisitors(int morningVisitors) {
        this.morningVisitors = morningVisitors;
    }

    public int getAfternoonVisitors() {
        return afternoonVisitors;
    }

    public void setAfternoonVisitors(int afternoonVisitors) {
        this.afternoonVisitors = afternoonVisitors;
    }

    public int getEveningVisitors() {
        return eveningVisitors;
    }

    public void setEveningVisitors(int eveningVisitors) {
        this.eveningVisitors = eveningVisitors;
    }

    public double getDemandRatio() {
        return demandRatio;
    }

    public void setDemandRatio(double demandRatio) {
        this.demandRatio = demandRatio;
    }

    public double getCalendarSurgeFactor() {
        return calendarSurgeFactor;
    }

    public void setCalendarSurgeFactor(double calendarSurgeFactor) {
        this.calendarSurgeFactor = calendarSurgeFactor;
    }

    public String getCalendarFactorReason() {
        return calendarFactorReason;
    }

    public void setCalendarFactorReason(String calendarFactorReason) {
        this.calendarFactorReason = calendarFactorReason;
    }

    public int getFutureCrowdScore() {
        return futureCrowdScore;
    }

    public void setFutureCrowdScore(int futureCrowdScore) {
        this.futureCrowdScore = futureCrowdScore;
    }

    public CrowdLevel getCrowdLevel() {
        return crowdLevel;
    }

    public void setCrowdLevel(CrowdLevel crowdLevel) {
        this.crowdLevel = crowdLevel;
    }

    public boolean isHolidayMatch() {
        return holidayMatch;
    }

    public void setHolidayMatch(boolean holidayMatch) {
        this.holidayMatch = holidayMatch;
    }

    public String getHolidayName() {
        return holidayName;
    }

    public void setHolidayName(String holidayName) {
        this.holidayName = holidayName;
    }

    public boolean isPeakSeasonMatch() {
        return peakSeasonMatch;
    }

    public void setPeakSeasonMatch(boolean peakSeasonMatch) {
        this.peakSeasonMatch = peakSeasonMatch;
    }
}
