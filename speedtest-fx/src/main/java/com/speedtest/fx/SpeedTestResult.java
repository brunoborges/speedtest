package com.speedtest.fx;

import com.google.gson.annotations.SerializedName;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SpeedTestResult {
    private String type;
    private String timestamp;
    private Ping ping;
    private Download download;
    private Upload upload;
    private String isp;
    private Interface iface;
    private Server server;
    private Result result;
    
    // Additional fields for scenarios
    private transient String scenarioName;
    private transient int executionNumber;
    private transient LocalDateTime executionTime;

    public static class Ping {
        private double jitter;
        private double latency;
        private double low;
        private double high;

        public double getJitter() { return jitter; }
        public double getLatency() { return latency; }
        public double getLow() { return low; }
        public double getHigh() { return high; }
    }

    public static class LatencyDetails {
        private double iqm;
        private double low;
        private double high;
        private double jitter;

        public double getIqm() { return iqm; }
        public double getLow() { return low; }
        public double getHigh() { return high; }
        public double getJitter() { return jitter; }
    }

    public static class Download {
        private long bandwidth;
        private long bytes;
        private int elapsed;
        private LatencyDetails latency;

        public long getBandwidth() { return bandwidth; }
        public double getMbps() { return bandwidth * 8.0 / 1_000_000; }
        public long getBytes() { return bytes; }
        public int getElapsed() { return elapsed; }
        public LatencyDetails getLatency() { return latency; }
    }

    public static class Upload {
        private long bandwidth;
        private long bytes;
        private int elapsed;
        private LatencyDetails latency;

        public long getBandwidth() { return bandwidth; }
        public double getMbps() { return bandwidth * 8.0 / 1_000_000; }
        public long getBytes() { return bytes; }
        public int getElapsed() { return elapsed; }
        public LatencyDetails getLatency() { return latency; }
    }

    public static class Interface {
        private String internalIp;
        private String name;
        private String macAddr;
        private boolean isVpn;
        private String externalIp;

        public String getInternalIp() { return internalIp; }
        public String getName() { return name; }
        public String getMacAddr() { return macAddr; }
        public boolean isVpn() { return isVpn; }
        public String getExternalIp() { return externalIp; }
    }

    public static class Server {
        private int id;
        private String host;
        private int port;
        private String name;
        private String location;
        private String country;
        private String ip;

        public int getId() { return id; }
        public String getHost() { return host; }
        public String getName() { return name; }
        public String getLocation() { return location; }
        public String getCountry() { return country; }
    }

    public static class Result {
        private String id;
        private String url;
        private boolean persisted;

        public String getId() { return id; }
        public String getUrl() { return url; }
    }

    public String getType() { return type; }
    public String getTimestamp() { return timestamp; }
    public Ping getPing() { return ping; }
    public Download getDownload() { return download; }
    public Upload getUpload() { return upload; }
    public String getIsp() { return isp; }
    public Interface getInterface() { return iface; }
    public Server getServer() { return server; }
    public Result getResult() { return result; }

    public String getScenarioName() { return scenarioName; }
    public void setScenarioName(String scenarioName) { this.scenarioName = scenarioName; }
    public int getExecutionNumber() { return executionNumber; }
    public void setExecutionNumber(int executionNumber) { this.executionNumber = executionNumber; }
    public LocalDateTime getExecutionTime() { return executionTime; }
    public void setExecutionTime(LocalDateTime executionTime) { this.executionTime = executionTime; }

    public String getFormattedTime() {
        if (executionTime != null) {
            return executionTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        }
        return "";
    }
}
