package com.speedtest.fx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.application.Platform;
import javafx.concurrent.Task;

import java.io.*;
import java.time.LocalDateTime;
import java.util.function.Consumer;

public class SpeedTestRunner {
    private final Gson gson = new GsonBuilder().create();
    private volatile boolean cancelled = false;
    private Process currentProcess;

    public Task<Void> runScenario(SpeedTestScenario scenario, 
                                   Consumer<SpeedTestResult> onResult, 
                                   Consumer<String> onProgress,
                                   Consumer<String> onError) {
        return new Task<>() {
            @Override
            protected Void call() throws Exception {
                cancelled = false;
                String command = scenario.buildCommand();
                
                for (int i = 0; i < scenario.getExecutionCount() && !cancelled && !isCancelled(); i++) {
                    final int execNum = i + 1;
                    final int total = scenario.getExecutionCount();
                    
                    // Show starting message
                    Platform.runLater(() -> onProgress.accept(
                        String.format("⏳ %s - Test %d/%d: Starting...", scenario.getName(), execNum, total)
                    ));
                    updateMessage("Running test " + execNum + "/" + total);

                    try {
                        ProcessBuilder pb = new ProcessBuilder();
                        pb.command("bash", "-c", command);
                        pb.redirectErrorStream(true);
                        
                        currentProcess = pb.start();
                        
                        // Update status to show test is running
                        Platform.runLater(() -> onProgress.accept(
                            String.format("🚀 %s - Test %d/%d: Running speedtest...", scenario.getName(), execNum, total)
                        ));
                        
                        StringBuilder output = new StringBuilder();
                        try (BufferedReader reader = new BufferedReader(
                                new InputStreamReader(currentProcess.getInputStream()))) {
                            String line;
                            while ((line = reader.readLine()) != null) {
                                output.append(line);
                            }
                        }
                        
                        int exitCode = currentProcess.waitFor();
                        
                        if (exitCode == 0 && !output.isEmpty()) {
                            String jsonOutput = output.toString().trim();
                            SpeedTestResult result = gson.fromJson(jsonOutput, SpeedTestResult.class);
                            result.setExecutionTime(LocalDateTime.now());
                            scenario.addResult(result);
                            
                            // Show completion with results summary
                            Platform.runLater(() -> {
                                onProgress.accept(String.format("✅ %s - Test %d/%d: Complete (↓%.1f Mbps ↑%.1f Mbps)", 
                                    scenario.getName(), execNum, total,
                                    result.getDownload().getMbps(), result.getUpload().getMbps()));
                                onResult.accept(result);
                            });
                        } else {
                            final String errorMsg = "Test " + execNum + " failed: " + output;
                            Platform.runLater(() -> {
                                onProgress.accept(String.format("❌ %s - Test %d/%d: Failed", scenario.getName(), execNum, total));
                                onError.accept(errorMsg);
                            });
                        }
                        
                    } catch (Exception e) {
                        final String errorMsg = "Error in test " + execNum + ": " + e.getMessage();
                        Platform.runLater(() -> {
                            onProgress.accept(String.format("❌ %s - Test %d/%d: Error", scenario.getName(), execNum, total));
                            onError.accept(errorMsg);
                        });
                    }
                    
                    updateProgress(execNum, scenario.getExecutionCount());
                }
                
                scenario.setCompleted(!cancelled && !isCancelled());
                return null;
            }
            
            @Override
            protected void cancelled() {
                cancel();
            }
        };
    }

    public void cancel() {
        cancelled = true;
        if (currentProcess != null && currentProcess.isAlive()) {
            currentProcess.destroyForcibly();
        }
    }
}
