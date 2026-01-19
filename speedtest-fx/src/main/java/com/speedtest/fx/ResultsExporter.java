package com.speedtest.fx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ResultsExporter {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public static class ExportedScenario {
        public String name;
        public String serverId;
        public String interfaceName;
        public int executionCount;
        public List<ExportedResult> results = new ArrayList<>();
    }

    public static class ExportedResult {
        public int executionNumber;
        public String executionTime;
        public double downloadMbps;
        public double uploadMbps;
        public double pingLatency;
        public double pingJitter;
        public String serverName;
        public String serverLocation;
        public String isp;
    }

    public static void exportToJson(List<SpeedTestScenario> scenarios, File file) throws IOException {
        List<ExportedScenario> exported = new ArrayList<>();
        
        for (SpeedTestScenario scenario : scenarios) {
            ExportedScenario es = new ExportedScenario();
            es.name = scenario.getName();
            es.serverId = scenario.getServerId();
            es.interfaceName = scenario.getInterfaceName();
            es.executionCount = scenario.getExecutionCount();
            
            for (SpeedTestResult result : scenario.getResults()) {
                ExportedResult er = new ExportedResult();
                er.executionNumber = result.getExecutionNumber();
                er.executionTime = result.getExecutionTime() != null ? 
                    result.getExecutionTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "";
                er.downloadMbps = result.getDownload().getMbps();
                er.uploadMbps = result.getUpload().getMbps();
                er.pingLatency = result.getPing().getLatency();
                er.pingJitter = result.getPing().getJitter();
                
                if (result.getServer() != null) {
                    er.serverName = result.getServer().getName();
                    er.serverLocation = result.getServer().getLocation();
                }
                
                er.isp = result.getIsp();
                es.results.add(er);
            }
            
            exported.add(es);
        }
        
        try (Writer writer = new FileWriter(file)) {
            gson.toJson(exported, writer);
        }
    }

    public static List<SpeedTestScenario> importFromJson(File file) throws IOException {
        List<SpeedTestScenario> scenarios = new ArrayList<>();
        
        try (Reader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<ExportedScenario>>(){}.getType();
            List<ExportedScenario> imported = gson.fromJson(reader, listType);
            
            for (ExportedScenario es : imported) {
                SpeedTestScenario scenario = new SpeedTestScenario(
                    es.name, es.serverId, es.interfaceName, es.executionCount
                );
                scenario.setCompleted(true);
                // Note: Full import would require reconstructing SpeedTestResult objects
                // For now, we use the exported data for display purposes
                scenarios.add(scenario);
            }
        }
        
        return scenarios;
    }

    public static String generateFileName() {
        return "speedtest_results_" + LocalDateTime.now().format(FILE_FORMAT) + ".json";
    }
}
