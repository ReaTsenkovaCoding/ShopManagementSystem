package Rea.service.impl;

import Rea.data.Cashier;
import Rea.data.Receipt;
import Rea.data.ReceiptItem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

class ReceiptServiceImplTest {

    private ReceiptServiceImpl receiptService;
    private Cashier cashier;
    private List<ReceiptItem> items;

    @BeforeEach
    void setup() {
        this.receiptService = new ReceiptServiceImpl();
        this.cashier = new Cashier("Maria Petrova", BigDecimal.valueOf(1800));

        this.items = new ArrayList<>();
        this.items.add(new ReceiptItem("Cheese", BigDecimal.valueOf(4.20), 2));
        this.items.add(new ReceiptItem("Detergent", BigDecimal.valueOf(5.88), 1));
    }

    // ==================== createReceipt() ====================

    @Test
    void when_receiptIsCreated_then_totalIsCalculatedCorrectly() {
        // (4.20 * 2) + (5.88 * 1) = 8.40 + 5.88 = 14.28
        Receipt receipt = this.receiptService.createReceipt(1, cashier, items);
        Assertions.assertEquals(0, BigDecimal.valueOf(14.28).compareTo(receipt.getTotalAmount()));
    }

    @Test
    void when_receiptIsCreated_then_receiptNumberIsCorrect() {
        Receipt receipt = this.receiptService.createReceipt(5, cashier, items);
        Assertions.assertEquals(5, receipt.getReceiptNumber());
    }

    @Test
    void when_receiptIsCreated_then_cashierIsCorrect() {
        Receipt receipt = this.receiptService.createReceipt(1, cashier, items);
        Assertions.assertEquals(cashier, receipt.getCashier());
    }

    @Test
    void when_receiptIsCreated_then_itemsAreCorrect() {
        Receipt receipt = this.receiptService.createReceipt(1, cashier, items);
        Assertions.assertEquals(2, receipt.getItems().size());
    }

    @Test
    void when_receiptIsCreatedWithEmptyItems_then_totalIsZero() {
        Receipt receipt = this.receiptService.createReceipt(1, cashier, new ArrayList<>());
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(receipt.getTotalAmount()));
    }

    @Test
    void when_receiptIsCreated_then_dateTimeIsNotNull() {
        Receipt receipt = this.receiptService.createReceipt(1, cashier, items);
        Assertions.assertNotNull(receipt.getDateTime());
    }
}