package com.example.support.ticket.dto;

public class TicketRatingStatisticsVO {

    private Long totalCount;
    private Double averageScore;
    private Long score1Count;
    private Long score2Count;
    private Long score3Count;
    private Long score4Count;
    private Long score5Count;

    public Long getTotalCount() { return totalCount; }
    public void setTotalCount(Long totalCount) { this.totalCount = totalCount; }
    public Double getAverageScore() { return averageScore; }
    public void setAverageScore(Double averageScore) { this.averageScore = averageScore; }
    public Long getScore1Count() { return score1Count; }
    public void setScore1Count(Long score1Count) { this.score1Count = score1Count; }
    public Long getScore2Count() { return score2Count; }
    public void setScore2Count(Long score2Count) { this.score2Count = score2Count; }
    public Long getScore3Count() { return score3Count; }
    public void setScore3Count(Long score3Count) { this.score3Count = score3Count; }
    public Long getScore4Count() { return score4Count; }
    public void setScore4Count(Long score4Count) { this.score4Count = score4Count; }
    public Long getScore5Count() { return score5Count; }
    public void setScore5Count(Long score5Count) { this.score5Count = score5Count; }
}
