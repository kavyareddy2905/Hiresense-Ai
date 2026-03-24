package com.hiresense.service;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class DockerService {
    public String runPythonCode(String code) {
        try {
            String fileName = "candidate_code_" + UUID.randomUUID() + ".py";
            Path temp = Files.createTempDirectory("candidate_code");
            Path script = temp.resolve(fileName);
            Files.writeString(script, code);
            ProcessBuilder builder = new ProcessBuilder("python", script.toAbsolutePath().toString());
            builder.redirectErrorStream(true);
            Process process = builder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            int exitCode = process.waitFor();
            Files.deleteIfExists(script);
            Files.deleteIfExists(temp);
            return "Exit:" + exitCode + "\n" + output.toString();
        } catch (IOException | InterruptedException e) {
            return "Error executing candidate code: " + e.getMessage();
        }
    }
}
