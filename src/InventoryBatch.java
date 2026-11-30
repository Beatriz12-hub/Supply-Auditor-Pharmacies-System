
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class InventoryBatch implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String batchID;
    private final String productID;

    private int quantity;

    private final LocalDate manufactureDate;
    private final LocalDate expiryDate;

    public InventoryBatch(
        String id,
        String productID,
        int qty,
        LocalDate mfg,
        LocalDate expiry
    ) {
        if (qty < 0) {
            throw new IllegalArgumentException(
                "Batch quantity cannot be negative."
            );
        }

        if (mfg == null || expiry == null ||
            expiry.isBefore(mfg)) {
            throw new IllegalArgumentException(
                "Check the manufacture and expiration dates."
            );
        }

        batchID = id;
        this.productID = productID;
        quantity = qty;
        manufactureDate = mfg;
        expiryDate = expiry;
    }

    public String getBatchID() {
        return batchID;
    }

    public String getProductID() {
        return productID;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getManufactureDate() {
        return manufactureDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void changeQuantity(int delta) {
        if (quantity + delta < 0) {
            throw new IllegalArgumentException(
                "Batch stock cannot become negative."
            );
        }

        quantity += delta;
    }

    public boolean validateBatch() {
        return quantity > 0 &&
            expiryDate.isAfter(LocalDate.now());
    }

    public boolean isExpired() {
        return !expiryDate.isAfter(LocalDate.now());
    }

    public long getRemainingDays() {
        return ChronoUnit.DAYS.between(
            LocalDate.now(),
            expiryDate
        );
    }
}
