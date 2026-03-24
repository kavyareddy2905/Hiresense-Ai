package com.hiresense.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "analysis_result")
public class AnalysisResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "text")
    private String jobDescription;

    @Column(columnDefinition = "text")
    private String mustHaveSkills;

    @Column(columnDefinition = "text")
    private String niceToHaveSkills;

    @Column(columnDefinition = "text")
    private String interviewQuestions;

    private Instant createdAt;

    public AnalysisResult() {}

    public AnalysisResult(String jobDescription, String mustHaveSkills, String niceToHaveSkills, String interviewQuestions) {
        this.jobDescription = jobDescription;
        this.mustHaveSkills = mustHaveSkills;
        this.niceToHaveSkills = niceToHaveSkills;
        this.interviewQuestions = interviewQuestions;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public String getMustHaveSkills() { return mustHaveSkills; }
    public void setMustHaveSkills(String mustHaveSkills) { this.mustHaveSkills = mustHaveSkills; }
    public String getNiceToHaveSkills() { return niceToHaveSkills; }
    public void setNiceToHaveSkills(String niceToHaveSkills) { this.niceToHaveSkills = niceToHaveSkills; }
    public String getInterviewQuestions() { return interviewQuestions; }
    public void setInterviewQuestions(String interviewQuestions) { this.interviewQuestions = interviewQuestions; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
