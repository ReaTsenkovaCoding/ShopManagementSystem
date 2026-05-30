package Rea.service;

import Rea.data.Cashier;
import Rea.data.Receipt;
import Rea.data.ReceiptItem;

import java.io.IOException;
import java.util.List;

public interface ReceiptService {
    Receipt createReceipt(int receiptNumber, Cashier cashier, List<ReceiptItem> items);
    void saveReceiptToFile(Receipt receipt) throws IOException;
    Receipt loadReceiptFromFile(String filePath) throws IOException, ClassNotFoundException;
    void serializeReceipt(Receipt receipt, String filePath) throws IOException;
    Receipt deserializeReceipt(String filePath) throws IOException, ClassNotFoundException;
}
