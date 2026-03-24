package com.hiresense.dto;

import java.util.List;

public class InterviewResponse {
    private String jobDescription;
    private List<String> questions;

    public InterviewResponse() {}
    public InterviewResponse(String jobDescription, List<String> questions) {
        this.jobDescription = jobDescription;
        this.questions = questions;
    }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public List<String> getQuestions() { return questions; }
    public void setQuestions(List<String> questions) { this.questions = questions; }
}
