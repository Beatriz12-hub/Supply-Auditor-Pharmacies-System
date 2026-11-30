
import java.util.*;

public class Auditor extends User {

    private static final long serialVersionUID = 1L;

    private final String assignedSection;
    private final List<AuditRecord> auditLogs = new ArrayList<>();

    public Auditor(
        String id,
        String name,
        String username,
        String password,
        String section
    ) {
        super(id, name, username, password);
        assignedSection = section;
    }

    public String getAssignedSection() {
        return assignedSection;
    }

    public List<AuditRecord> getAuditLogs() {
        return Collections.unmodifiableList(auditLogs);
    }

    public void addAuditLog(AuditRecord record) {
        auditLogs.add(record);
    }

    public AuditRecord conductAudit(
        String id,
        String date,
        Product product,
        int physicalCount
    ) {
        int variance = physicalCount - product.getStockQuantity();

        String status = variance == 0
            ? "BALANCED"
            : variance < 0
                ? "SHORTAGE (" + variance + ")"
                : "SURPLUS (+" + variance + ")";

        List<String> details = new ArrayList<>();

        details.add(
            product.getProductID() + " - " +
            product.getName() +
            " | System: " + product.getStockQuantity() +
            " | Physical: " + physicalCount +
            " | " + status
        );

        AuditRecord record = new AuditRecord(
            id,
            date,
            getUserID(),
            details,
            status
        );

        addAuditLog(record);
        return record;
    }

    @Override
    public String getRole() {
        return "Inventory Auditor";
    }
}
