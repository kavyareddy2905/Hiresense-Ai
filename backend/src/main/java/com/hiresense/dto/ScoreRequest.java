package com.hiresense.dto;

import java.util.Map;

public class ScoreRequest {
    private String jobDescription;
    private Map<String, String> answers;

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public Map<String, String> getAnswers() { return answers; }
    public void setAnswers(Map<String, String> answers) { this.answers = answers; }
}
