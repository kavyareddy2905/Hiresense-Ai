package com.hiresense.controller;

import com.hiresense.dto.CandidateCodeRequest;
import com.hiresense.dto.JobDescriptionRequest;
import com.hiresense.model.AnalysisResult;
import com.hiresense.repo.AnalysisResultRepository;
import com.hiresense.service.AnalysisService;
import com.hiresense.service.DockerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AnalysisController {
    private final AnalysisService analysisService;
    private final DockerService dockerService;
    private final AnalysisResultRepository repository;

    public AnalysisController(AnalysisService analysisService, DockerService dockerService, AnalysisResultRepository repository) {
        this.analysisService = analysisService;
        this.dockerService = dockerService;
        this.repository = repository;
    }

    @PostMapping("/analyze")
    public CompletableFuture<ResponseEntity<AnalysisResult>> analyze(@RequestBody JobDescriptionRequest request) {
        return analysisService.analyze(request).thenApply(ResponseEntity::ok);
    }

    @GetMapping("/history")
    public ResponseEntity<List<AnalysisResult>> history() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping("/sandbox/run")
    public ResponseEntity<String> runCode(@RequestBody CandidateCodeRequest request) {
        String code = request.getCode();
        if (code == null || code.isBlank()) return ResponseEntity.badRequest().body("Code required");
        String output = dockerService.runPythonCode(code);
        return ResponseEntity.ok(output);
    }
}
