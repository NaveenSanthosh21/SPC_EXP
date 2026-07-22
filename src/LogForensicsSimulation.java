import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import java.util.*;

public class LogForensicsSimulation {

    public static void main(String[] args) {
        int numUsers = 1;
        Calendar calendar = Calendar.getInstance();
        CloudSim.init(numUsers, calendar, false);

        List<LogEntry> logData = generateLogData();
        List<LogEntry> suspiciousActivities = detectSuspiciousActivities(logData);
        List<LogEntry> anomalies = detectAnomalies(logData);

        printSuspiciousActivities(suspiciousActivities); 
        printAnomalies(anomalies);
    }

    private static List<LogEntry> generateLogData() {
        List<LogEntry> logData = new ArrayList<>();
        logData.add(new LogEntry(new Date(), "192.168.1.10", "10.0.0.1", "Successful Login"));
        logData.add(new LogEntry(new Date(), "192.168.1.50", "10.0.0.1", "Failed Login Attempt"));
        logData.add(new LogEntry(new Date(), "192.168.1.50", "10.0.0.1", "Brute Force Warning"));
        return logData;
    }

    private static List<LogEntry> detectSuspiciousActivities(List<LogEntry> logData) {
        List<LogEntry> suspicious = new ArrayList<>();
        for (LogEntry entry : logData) {
            if (entry.getMessage().contains("Failed") || entry.getMessage().contains("Brute Force")) {
                suspicious.add(entry);
            }
        }
        return suspicious;
    }

    private static List<LogEntry> detectAnomalies(List<LogEntry> logData) {
        List<LogEntry> anomalies = new ArrayList<>();
        for (LogEntry entry : logData) {
            if (entry.getMessage().contains("Warning")) {
                anomalies.add(entry);
            }
        }
        return anomalies;
    }

    private static void printSuspiciousActivities(List<LogEntry> suspiciousActivities) {
        System.out.println("--- Detected Suspicious Activities ---");
        for (LogEntry entry : suspiciousActivities) {
            System.out.println(entry);
        }
    }

    private static void printAnomalies(List<LogEntry> anomalies) {
        System.out.println("--- Detected Anomalies ---");
        for (LogEntry entry : anomalies) {
            System.out.println(entry);
        }
    }

    public static class LogEntry {
        private Date timestamp;
        private String sourceIp;
        private String destIp;
        private String message;

        public LogEntry(Date timestamp, String sourceIp, String destIp, String message) {
            this.timestamp = timestamp;
            this.sourceIp = sourceIp;
            this.destIp = destIp;
            this.message = message;
        }

        public Date getTimestamp() { return timestamp; }
        public String getSourceIp() { return sourceIp; }
        public String getDestIp() { return destIp; }
        public String getMessage() { return message; }

        @Override
        public String toString() {
            return String.format("[%s] %s -> %s: %s", timestamp, sourceIp, destIp, message);
        }
    }
}