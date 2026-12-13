package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.TouristPlace;

public class AlternativePlaceDto {
    private TouristPlace place;
    private int effectiveScore;
    private CrowdLevel effectiveLevel;
    private int predictedScore;
    private CrowdLevel predictedLevel;
    private CrowdLevel liveLevel;

    public TouristPlace getPlace() {
        return place;
    }

    public void setPlace(TouristPlace place) {
        this.place = place;
    }

    public int getEffectiveScore() {
        return effectiveScore;
    }

    public void setEffectiveScore(int effectiveScore) {
        this.effectiveScore = effectiveScore;
    }

    public CrowdLevel getEffectiveLevel() {
        return effectiveLevel;
    }

    public void setEffectiveLevel(CrowdLevel effectiveLevel) {
        this.effectiveLevel = effectiveLevel;
    }

    public int getPredictedScore() {
        return predictedScore;
    }

    public void setPredictedScore(int predictedScore) {
        this.predictedScore = predictedScore;
    }

    public CrowdLevel getPredictedLevel() {
        return predictedLevel;
    }

    public void setPredictedLevel(CrowdLevel predictedLevel) {
        this.predictedLevel = predictedLevel;
    }

    public CrowdLevel getLiveLevel() {
        return liveLevel;
    }

    public void setLiveLevel(CrowdLevel liveLevel) {
        this.liveLevel = liveLevel;
    }
}
