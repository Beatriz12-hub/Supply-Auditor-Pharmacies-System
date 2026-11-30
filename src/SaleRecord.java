import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SaleRecord implements Auditable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String transactionID;
    private final String productID;
    private final String pharmacistId;

    private final int quantitySold;
    private final double totalPrice;

    private final LocalDateTime saleDate;

    public SaleRecord(
        String id,
        String productID,
        int qty,
        double total,
        String pharmacist
    ) {
        transactionID = id;
        this.productID = productID;
        quantitySold = qty;
        totalPrice = total;
        pharmacistId = pharmacist;
        saleDate = LocalDateTime.now();
    }

    public String getTransactionID() {
        return transactionID;
    }

    public String getProductID() {
        return productID;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public String getPharmacistId() {
        return pharmacistId;
    }

    public String getReceiptDetails() {
        return String.format(
            "%s | %s | Qty %d | ₱%.2f | Pharmacist %s | %s",
            transactionID,
            productID,
            quantitySold,
            totalPrice,
            pharmacistId,
            saleDate.format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
            )
        );
    }

    @Override
    public String generateSummaryLine() {
        return getReceiptDetails();
    }
}
