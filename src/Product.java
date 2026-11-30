import java.io.Serializable;
import java.time.LocalDate;

public class Product implements Auditable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String productID;
    private final String name;
    private final String category;

    private final double unitPrice;

    private int stockQuantity;
    private LocalDate expirationDate;

    public Product(
        String id,
        String name,
        String category,
        double price,
        int qty,
        LocalDate expiry
    ) {
        if (id == null || id.isBlank() ||
            name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Medicine ID and name are required."
            );
        }

        if (price < 0 || qty < 0) {
            throw new IllegalArgumentException(
                "Price and quantity cannot be negative."
            );
        }

        productID = id;
        this.name = name;
        this.category = category == null ? "General" : category;
        unitPrice = price;
        stockQuantity = qty;
        expirationDate = expiry;
    }

    public String getProductID() {
        return productID;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void updateStock(int delta) {
        if (stockQuantity + delta < 0) {
            throw new IllegalArgumentException("Insufficient stock.");
        }

        stockQuantity += delta;
    }

    public void setStockQuantity(int qty) {
        if (qty < 0) {
            throw new IllegalArgumentException(
                "Stock cannot be negative."
            );
        }

        stockQuantity = qty;
    }

    public void setExpirationDate(LocalDate date) {
        expirationDate = date;
    }

    public boolean isExpired() {
        return expirationDate != null &&
            !expirationDate.isAfter(LocalDate.now());
    }

    public boolean isNearingExpiration() {
        return expirationDate != null &&
            !isExpired() &&
            expirationDate.isBefore(LocalDate.now().plusDays(31));
    }

    public boolean isLowStock() {
        return stockQuantity < 15;
    }

    public String getDetails() {
        return String.format(
            "%s | %s | %s | ₱%.2f | %d units",
            productID,
            name,
            category,
            unitPrice,
            stockQuantity
        );
    }

    @Override
    public String generateSummaryLine() {
        String status = isExpired()
            ? "EXPIRED"
            : isNearingExpiration()
                ? "EXPIRING SOON"
                : isLowStock()
                    ? "LOW STOCK"
                    : "OK";

        return getDetails() +
            " | Expiry: " + expirationDate +
            " | " + status;
    }
}
