package com.pune.crowdprediction.dto;

import com.pune.crowdprediction.model.CrowdLevel;
import com.pune.crowdprediction.model.LiveCrowdReport;
import com.pune.crowdprediction.model.ParkingStatus;

import java.util.List;

public class LiveCrowdSummary {
    private List<LiveCrowdReport> recentReports;
    private int liveScore;
    private CrowdLevel liveCrowdLevel;
    private ParkingStatus latestParkingStatus;
    private Integer averageWaitMinutes;
    private long verifiedCount;

    public List<LiveCrowdReport> getRecentReports() {
        return recentReports;
    }

    public void setRecentReports(List<LiveCrowdReport> recentReports) {
        this.recentReports = recentReports;
    }

    public int getLiveScore() {
        return liveScore;
    }

    public void setLiveScore(int liveScore) {
        this.liveScore = liveScore;
    }

    public CrowdLevel getLiveCrowdLevel() {
        return liveCrowdLevel;
    }

    public void setLiveCrowdLevel(CrowdLevel liveCrowdLevel) {
        this.liveCrowdLevel = liveCrowdLevel;
    }

    public ParkingStatus getLatestParkingStatus() {
        return latestParkingStatus;
    }

    public void setLatestParkingStatus(ParkingStatus latestParkingStatus) {
        this.latestParkingStatus = latestParkingStatus;
    }

    public Integer getAverageWaitMinutes() {
        return averageWaitMinutes;
    }

    public void setAverageWaitMinutes(Integer averageWaitMinutes) {
        this.averageWaitMinutes = averageWaitMinutes;
    }

    public long getVerifiedCount() {
        return verifiedCount;
    }

    public void setVerifiedCount(long verifiedCount) {
        this.verifiedCount = verifiedCount;
    }

    public boolean hasReports() {
        return recentReports != null && !recentReports.isEmpty();
    }
}
