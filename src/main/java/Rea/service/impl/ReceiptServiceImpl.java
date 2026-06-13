package Rea.service.impl;

import Rea.data.Cashier;
import Rea.data.Receipt;
import Rea.data.ReceiptItem;
import Rea.service.ReceiptService;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReceiptServiceImpl implements ReceiptService {
    @Override
    public Receipt createReceipt(int receiptNumber, Cashier cashier, List<ReceiptItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for(ReceiptItem item : items){
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(itemTotal);
        }
        return new Receipt(receiptNumber, cashier, items, total.setScale(2, RoundingMode.HALF_UP));
    }

    @Override
    public void saveReceiptToFile(Receipt receipt) throws IOException {
        String fileName = String.format("receipt_%05d.txt", receipt.getReceiptNumber());
        //%d = insert an integer here
        //05 = pad with zeros until it's 5 digits wide

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))){
            writer.write("========== RECEIPT ==========");
            writer.newLine();
            writer.write("Receipt #: " + receipt.getReceiptNumber());
            writer.newLine();
            writer.write("Cashier: " + receipt.getCashier().getName());
            writer.newLine();
            writer.write("Date: " + receipt.getDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            writer.newLine();
            writer.write("-----------------------------");
            writer.newLine();
            for (ReceiptItem item : receipt.getItems()) {
                writer.write(item.getProductName() + " x" + item.getQuantity() + "  | " + item.getPrice());
                writer.newLine();
            }
            writer.write("-----------------------------");
            writer.newLine();
            writer.write("TOTAL: " + receipt.getTotalAmount());
            writer.newLine();
            writer.write("=============================");

        }
    }

    @Override
    public Receipt loadReceiptFromFile(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (Receipt) ois.readObject();
        }
    }

    @Override
    public void serializeReceipt(Receipt receipt, String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(receipt);
        }
    }

    @Override
    public Receipt deserializeReceipt(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (Receipt) ois.readObject();
        }
    }
}
