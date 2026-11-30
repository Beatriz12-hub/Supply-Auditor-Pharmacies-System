import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class PharmacySystemManager {

    private static final String DATA_FILE = "pharmacare-data.ser";

    private Map<String, User> users = new LinkedHashMap<>();
    private Map<String, Product> products = new LinkedHashMap<>();

    private List<InventoryBatch> batches = new ArrayList<>();
    private List<SaleRecord> sales = new ArrayList<>();
    private List<AuditRecord> auditRecords = new ArrayList<>();

    private static class StoreData implements Serializable {
        private static final long serialVersionUID = 1L;

        Map<String, User> users;
        Map<String, Product> products;
        List<InventoryBatch> batches;
        List<SaleRecord> sales;
        List<AuditRecord> audits;
    }

    public PharmacySystemManager() {
        loadData();
    }

    private void loadData() {
        File file = new File(DATA_FILE);

        if (!file.exists()) return;

        try (ObjectInputStream in =
                 new ObjectInputStream(new FileInputStream(file))) {

            StoreData data = (StoreData) in.readObject();

            users = data.users == null
                ? new LinkedHashMap<>() : data.users;

            products = data.products == null
                ? new LinkedHashMap<>() : data.products;

            batches = data.batches == null
                ? new ArrayList<>() : data.batches;

            sales = data.sales == null
                ? new ArrayList<>() : data.sales;

            auditRecords = data.audits == null
                ? new ArrayList<>() : data.audits;

            synchronizeAllProducts();

        } catch (Exception e) {
            throw new IllegalStateException(
                "Could not load saved pharmacy data. " +
                "Check whether the data file is damaged. " +
                e.getMessage(), e
            );
        }
    }

    public synchronized void saveData() {
        StoreData data = new StoreData();

        data.users = users;
        data.products = products;
        data.batches = batches;
        data.sales = sales;
        data.audits = auditRecords;

        File target = new File(DATA_FILE);
        File temp = new File(DATA_FILE + ".tmp");

        try (ObjectOutputStream out =
                 new ObjectOutputStream(new FileOutputStream(temp))) {

            out.writeObject(data);

        } catch (IOException e) {
            throw new IllegalStateException(
                "Unable to save data: " + e.getMessage(), e
            );
        }

        if (target.exists() && !target.delete()) {
            throw new IllegalStateException(
                "Could not replace the previous data file."
            );
        }

        if (!temp.renameTo(target)) {
            throw new IllegalStateException(
                "Could not finalize the saved data file."
            );
        }
    }

    public synchronized User registerAccount(
        String name,
        String username,
        String password,
        String role,
        String extra
    ) {
        if (name == null || name.isBlank() ||
            username == null || username.isBlank() ||
            password == null || password.length() < 6) {

            throw new IllegalArgumentException(
                "Enter your name, username, and a password " +
                "with at least 6 characters."
            );
        }

        String key = username.trim().toLowerCase(Locale.ROOT);

        if (users.containsKey(key)) {
            throw new IllegalArgumentException(
                "That username is already taken."
            );
        }

        String id;

        if ("Pharmacist".equals(role)) {
            id = nextUserId("PH");
        } else if ("Inventory Auditor".equals(role)) {
            id = nextUserId("AU");
        } else {
            throw new IllegalArgumentException(
                "Choose a valid account role."
            );
        }

        User user;

        if ("Pharmacist".equals(role)) {
            user = new Pharmacist(
                id, name.trim(), key, password,
                extra == null ? "Not provided" : extra.trim()
            );
        } else {
            user = new Auditor(
                id, name.trim(), key, password,
                extra == null || extra.isBlank()
                    ? "General Inventory" : extra.trim()
            );
        }

        users.put(key, user);
        saveData();

        return user;
    }

    private String nextUserId(String prefix) {
        int max = 0;

        for (User user : users.values()) {
            if (user.getUserID().startsWith(prefix + "-")) {
                try {
                    max = Math.max(
                        max,
                        Integer.parseInt(
                            user.getUserID().substring(3)
                        )
                    );
                } catch (Exception ignored) {
                }
            }
        }

        return prefix + "-" + String.format("%04d", max + 1);
    }

    public User authenticate(String username, String password) {
        if (username == null) return null;

        User user = users.get(
            username.trim().toLowerCase(Locale.ROOT)
        );

        return user != null && user.checkPassword(password)
            ? user : null;
    }

    public Collection<User> getAllUsers() {
        return Collections.unmodifiableCollection(users.values());
    }

    public void addProductWithBatch(Product product, InventoryBatch batch) {
        if (products.containsKey(product.getProductID())) {
            throw new IllegalArgumentException(
                "Medicine ID already exists."
            );
        }

        if (!product.getProductID().equals(batch.getProductID())) {
            throw new IllegalArgumentException(
                "Batch must belong to the selected medicine."
            );
        }

        products.put(product.getProductID(), product);
        batches.add(batch);

        synchronizeProduct(product.getProductID());
        saveData();
    }

    public void receiveStock(
        String productID,
        int qty,
        LocalDate mfg,
        LocalDate expiry
    ) {
        requireProduct(productID);

        if (qty <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        InventoryBatch batch = new InventoryBatch(
            nextBatchId(), productID, qty, mfg, expiry
        );

        batches.add(batch);

        synchronizeProduct(productID);
        saveData();
    }

    private String nextBatchId() {
        int max = 0;

        for (InventoryBatch batch : batches) {
            try {
                max = Math.max(
                    max,
                    Integer.parseInt(
                        batch.getBatchID().replaceAll("\\D", "")
                    )
                );
            } catch (Exception ignored) {
            }
        }

        return "BCH-" + String.format("%04d", max + 1);
    }

    public void removeProduct(String id) {
        if (!products.containsKey(id)) {
            throw new IllegalArgumentException(
                "Medicine not found."
            );
        }

        products.remove(id);
        batches.removeIf(
            batch -> batch.getProductID().equals(id)
        );

        saveData();
    }

    public Collection<Product> getAllProducts() {
        return Collections.unmodifiableCollection(products.values());
    }

    public Product getProduct(String id) {
        return products.get(id);
    }

    public List<InventoryBatch> getAllBatches() {
        return Collections.unmodifiableList(batches);
    }

    public List<InventoryBatch> getBatchesForProduct(String id) {
        List<InventoryBatch> result = new ArrayList<>();

        for (InventoryBatch batch : batches) {
            if (batch.getProductID().equals(id)) {
                result.add(batch);
            }
        }

        return result;
    }

    public List<SaleRecord> getAllSales() {
        return Collections.unmodifiableList(sales);
    }

    public List<AuditRecord> getAllAuditRecords() {
        return Collections.unmodifiableList(auditRecords);
    }

    private Product requireProduct(String id) {
        Product product = products.get(id);

        if (product == null) {
            throw new IllegalArgumentException(
                "Medicine ID not found."
            );
        }

        return product;
    }

    private void synchronizeProduct(String id) {
        Product product = products.get(id);

        if (product == null) return;

        int total = 0;
        LocalDate nearest = null;

        for (InventoryBatch batch : batches) {
            if (batch.getProductID().equals(id)) {
                total += batch.getQuantity();

                if (batch.getQuantity() > 0 &&
                    (nearest == null ||
                     batch.getExpiryDate().isBefore(nearest))) {

                    nearest = batch.getExpiryDate();
                }
            }
        }

        product.setStockQuantity(total);

        if (nearest != null) {
            product.setExpirationDate(nearest);
        }
    }

    private void synchronizeAllProducts() {
        for (String id : products.keySet()) {
            synchronizeProduct(id);
        }
    }

    public SaleRecord processSale(
        String id,
        int qty,
        String pharmacistID
    ) {
        Product product = requireProduct(id);

        if (qty <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        if (product.getStockQuantity() < qty) {
            throw new IllegalArgumentException(
                "Insufficient stock. Available: " +
                product.getStockQuantity()
            );
        }

        List<InventoryBatch> eligible = new ArrayList<>();

        for (InventoryBatch batch : batches) {
            if (batch.getProductID().equals(id) &&
                batch.getQuantity() > 0 &&
                !batch.isExpired()) {

                eligible.add(batch);
            }
        }

        eligible.sort(
            Comparator.comparing(InventoryBatch::getExpiryDate)
        );

        int usable = eligible.stream()
            .mapToInt(InventoryBatch::getQuantity)
            .sum();

        if (usable < qty) {
            throw new IllegalArgumentException(
                "Only " + usable +
                " unexpired units are available. " +
                "Expired stock cannot be sold."
            );
        }

        int remaining = qty;

        for (InventoryBatch batch : eligible) {
            int take = Math.min(
                remaining, batch.getQuantity()
            );

            batch.changeQuantity(-take);
            remaining -= take;

            if (remaining == 0) break;
        }

        synchronizeProduct(id);

        SaleRecord sale = new SaleRecord(
            "TXN-" + String.format("%05d", sales.size() + 1),
            id,
            qty,
            qty * product.getUnitPrice(),
            pharmacistID
        );

        sales.add(sale);
        saveData();

        return sale;
    }

    public AuditRecord recordAudit(
        Auditor auditor,
        String id,
        int physicalCount
    ) {
        Product product = requireProduct(id);

        if (physicalCount < 0) {
            throw new IllegalArgumentException(
                "Physical count cannot be negative."
            );
        }

        AuditRecord record = auditor.conductAudit(
            "AUD-" + String.format("%05d", auditRecords.size() + 1),
            LocalDate.now().toString(),
            product,
            physicalCount
        );

        auditRecords.add(record);
        saveData();

        return record;
    }

    public int calculateDiscrepancy(String id, int physical) {
        Product product = products.get(id);

        return product == null
            ? 0
            : physical - product.getStockQuantity();
    }

    public List<String> checkExpirationAndLowStockAlerts() {
        List<String> alerts = new ArrayList<>();

        for (Product product : products.values()) {
            for (InventoryBatch batch :
                 getBatchesForProduct(product.getProductID())) {

                if (batch.getQuantity() > 0 && batch.isExpired()) {
                    alerts.add(
                        "EXPIRED BATCH | " + product.getName() +
                        " | " + batch.getBatchID() +
                        " | " + batch.getQuantity() +
                        " units | " + batch.getExpiryDate()
                    );

                } else if (batch.getQuantity() > 0 &&
                           batch.getRemainingDays() <= 30) {

                    alerts.add(
                        "EXPIRING SOON | " + product.getName() +
                        " | " + batch.getBatchID() +
                        " | " + batch.getRemainingDays() +
                        " days left"
                    );
                }
            }

            if (product.isLowStock()) {
                alerts.add(
                    "LOW STOCK | " + product.getName() +
                    " | " + product.getStockQuantity() +
                    " units remaining"
                );
            }
        }

        return alerts;
    }

    public String generateAuditReportText() {
        StringBuilder report = new StringBuilder();

        report.append(
            "PHARMACARE - SUPPLY AUDITOR FOR PHARMACIES\n"
        );

        report.append("Generated: ")
            .append(LocalDate.now())
            .append("\n\nINVENTORY\n");

        for (Product product : products.values()) {
            report.append(product.generateSummaryLine())
                .append('\n');
        }

        report.append("\nBATCHES\n");

        for (InventoryBatch batch : batches) {
            report.append(batch.getBatchID())
                .append(" | ")
                .append(batch.getProductID())
                .append(" | ")
                .append(batch.getQuantity())
                .append(" units | ")
                .append(batch.getExpiryDate())
                .append('\n');
        }

        report.append("\nALERTS\n");

        List<String> alerts = checkExpirationAndLowStockAlerts();

        if (alerts.isEmpty()) {
            report.append("No active alerts.\n");
        } else {
            for (String alert : alerts) {
                report.append(alert).append('\n');
            }
        }

        report.append("\nSALES\n");

        for (SaleRecord sale : sales) {
            report.append(sale.generateSummaryLine()).append('\n');
        }

        report.append("\nAUDIT HISTORY\n");

        for (AuditRecord audit : auditRecords) {
            report.append(audit.generateSummaryLine()).append('\n');
        }

        return report.toString();
    }
}
