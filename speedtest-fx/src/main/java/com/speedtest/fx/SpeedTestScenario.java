package com.speedtest.fx;

import java.util.ArrayList;
import java.util.List;
import java.util.DoubleSummaryStatistics;

public class SpeedTestScenario {
    private String name;
    private String serverId;
    private String interfaceName;
    private int executionCount;
    private boolean completed;
    private List<SpeedTestResult> results;

    public SpeedTestScenario(String name, String serverId, String interfaceName, int executionCount) {
        this.name = name;
        this.serverId = serverId;
        this.interfaceName = interfaceName;
        this.executionCount = executionCount;
        this.completed = false;
        this.results = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getServerId() { return serverId; }
    public void setServerId(String serverId) { this.serverId = serverId; }
    public String getInterfaceName() { return interfaceName; }
    public void setInterfaceName(String interfaceName) { this.interfaceName = interfaceName; }
    public int getExecutionCount() { return executionCount; }
    public void setExecutionCount(int executionCount) { this.executionCount = executionCount; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public List<SpeedTestResult> getResults() { return results; }

    public void addResult(SpeedTestResult result) {
        result.setScenarioName(name);
        result.setExecutionNumber(results.size() + 1);
        results.add(result);
    }

    public double getAverageDownload() {
        if (results.isEmpty()) return 0;
        return results.stream()
                .mapToDouble(r -> r.getDownload().getMbps())
                .average()
                .orElse(0);
    }

    public double getAverageUpload() {
        if (results.isEmpty()) return 0;
        return results.stream()
                .mapToDouble(r -> r.getUpload().getMbps())
                .average()
                .orElse(0);
    }

    public double getAveragePing() {
        if (results.isEmpty()) return 0;
        return results.stream()
                .mapToDouble(r -> r.getPing().getLatency())
                .average()
                .orElse(0);
    }

    public double getAverageJitter() {
        if (results.isEmpty()) return 0;
        return results.stream()
                .mapToDouble(r -> r.getPing().getJitter())
                .average()
                .orElse(0);
    }

    public DoubleSummaryStatistics getDownloadStats() {
        return results.stream()
                .mapToDouble(r -> r.getDownload().getMbps())
                .summaryStatistics();
    }

    public DoubleSummaryStatistics getUploadStats() {
        return results.stream()
                .mapToDouble(r -> r.getUpload().getMbps())
                .summaryStatistics();
    }

    public DoubleSummaryStatistics getPingStats() {
        return results.stream()
                .mapToDouble(r -> r.getPing().getLatency())
                .summaryStatistics();
    }

    public DoubleSummaryStatistics getJitterStats() {
        return results.stream()
                .mapToDouble(r -> r.getPing().getJitter())
                .summaryStatistics();
    }

    public String buildCommand() {
        StringBuilder cmd = new StringBuilder("speedtest -f json -p no");
        if (serverId != null && !serverId.isBlank()) {
            cmd.append(" -s ").append(serverId.trim());
        }
        if (interfaceName != null && !interfaceName.isBlank()) {
            cmd.append(" -I ").append(interfaceName.trim());
        }
        return cmd.toString();
    }

    @Override
    public String toString() {
        return name + " (" + results.size() + "/" + executionCount + ")";
    }
}
