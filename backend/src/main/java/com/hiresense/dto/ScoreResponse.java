package com.hiresense.dto;

public class ScoreResponse {
    private int score;
    private String feedback;

    public ScoreResponse() {}
    public ScoreResponse(int score, String feedback) {
        this.score = score;
        this.feedback = feedback;
    }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
}
