
import java.io.*;
import java.util.*;

public class AuditRecord implements Auditable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String auditID;
    private final String date;
    private final String auditorID;
    private final String status;

    private final List<String> discrepancyList;

    public AuditRecord(
        String id,
        String date,
        String auditor,
        List<String> findings,
        String status
    ) {
        auditID = id;
        this.date = date;
        auditorID = auditor;
        discrepancyList = new ArrayList<>(findings);
        this.status = status;
    }

    public String getAuditID() {
        return auditID;
    }

    public String getDate() {
        return date;
    }

    public String getAuditorID() {
        return auditorID;
    }

    public List<String> getDiscrepancyList() {
        return Collections.unmodifiableList(discrepancyList);
    }

    public String getStatus() {
        return status;
    }

    public void exportReport(String path) throws IOException {
        try (FileWriter writer = new FileWriter(path, true)) {
            writer.write(generateSummaryLine() +
                System.lineSeparator());
        }
    }

    @Override
    public String generateSummaryLine() {
        return "[" + auditID + "] " +
            date +
            " | Auditor: " + auditorID +
            " | " + String.join("; ", discrepancyList) +
            " | " + status;
    }
}

