package Rea.data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Receipt implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private int receiptNumber;
    private Cashier cashier;
    private LocalDateTime dateTime;
    private List<ReceiptItem> items;
    private BigDecimal totalAmount;

    public Receipt(int receiptNumber, Cashier cashier, List<ReceiptItem> items, BigDecimal totalAmount) {
        this.id = UUID.randomUUID();
        this.receiptNumber = receiptNumber;
        this.cashier = cashier;
        this.dateTime = LocalDateTime.now();
        this.items = items;
        this.totalAmount = totalAmount;
    }

    public UUID getId() {
        return id;
    }

    public int getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(int receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public Cashier getCashier() {
        return cashier;
    }

    public void setCashier(Cashier cashier) {
        this.cashier = cashier;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public List<ReceiptItem> getItems() {
        return items;
    }

    public void setItems(List<ReceiptItem> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public String toString() {
        return "Receipt{" +
                "id=" + id +
                ", receiptNumber=" + receiptNumber +
                ", cashier=" + cashier +
                ", dateTime=" + dateTime +
                ", items=" + items +
                ", totalAmount=" + totalAmount +
                '}';
    }
}
