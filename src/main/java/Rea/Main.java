package Rea;

import Rea.data.*;
import Rea.exceptions.ExpiredProductsException;
import Rea.exceptions.InsufficientFundsException;
import Rea.exceptions.InsufficientStockException;
import Rea.service.impl.ProductServiceImpl;
import Rea.service.impl.ReceiptServiceImpl;
import Rea.service.impl.ShopServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {

        Shop shop = new Shop("Fresh Mart");

        Cashier cashier1 = new Cashier("Maria Petrova", BigDecimal.valueOf(1800));
        Cashier cashier2 = new Cashier("Georgi Dimitrov", BigDecimal.valueOf(1600));
        shop.getCashiers().add(cashier1);
        shop.getCashiers().add(cashier2);

        CashRegister register1 = new CashRegister(1, cashier1);
        CashRegister register2 = new CashRegister(2, cashier2);
        shop.getCashRegisters().add(register1);
        shop.getCashRegisters().add(register2);

        Product cheese = new Product("Cheese", BigDecimal.valueOf(3.50),
                ProductCategory.FOOD, LocalDate.now().plusDays(20), 30);

        Product butter = new Product("Butter", BigDecimal.valueOf(2.80),
                ProductCategory.FOOD, LocalDate.now().plusDays(4), 15);

        Product detergent = new Product("Detergent", BigDecimal.valueOf(4.20),
                ProductCategory.NON_FOOD, LocalDate.now().plusDays(500), 25);

        Product expiredYoghurt = new Product("Yoghurt", BigDecimal.valueOf(1.00),
                ProductCategory.FOOD, LocalDate.now().minusDays(2), 5);

        shop.getInventory().add(cheese);
        shop.getInventory().add(butter);
        shop.getInventory().add(detergent);
        shop.getInventory().add(expiredYoghurt);

        ShopServiceImpl shopService = new ShopServiceImpl();
        ReceiptServiceImpl receiptService = new ReceiptServiceImpl();
        ProductServiceImpl productService = new ProductServiceImpl();

        // === SELLING PRICES ===
        System.out.println("========== SELLING PRICES ==========");
        System.out.println("Cheese (normal):       " + productService.calculateSellingPrice(cheese));
        System.out.println("Butter (near expiry):  " + productService.calculateSellingPrice(butter));
        System.out.println("Detergent (non-food):  " + productService.calculateSellingPrice(detergent));
        System.out.println("Yoghurt (expired):     " + productService.calculateSellingPrice(expiredYoghurt));

        // === SUCCESSFUL SALE ===
        System.out.println("\n========== SALE #1 (successful) ==========");
        Map<Product, Integer> cart1 = new HashMap<>();
        cart1.put(cheese, 2);
        cart1.put(detergent, 1);

        try {
            Receipt receipt1 = shopService.sellProducts(shop, cart1, BigDecimal.valueOf(50), 1, 1);
            System.out.println("Sale successful!");
            System.out.println("Total: " + receipt1.getTotalAmount());
            System.out.println("Cashier: " + receipt1.getCashier().getName());

            receiptService.saveReceiptToFile(receipt1);
            System.out.println("Receipt saved to: receipt_00001.txt");

            receiptService.serializeReceipt(receipt1, "receipt_00001.ser");
            System.out.println("Receipt serialized to: receipt_00001.ser");

            Receipt loaded = receiptService.deserializeReceipt("receipt_00001.ser");
            System.out.println("Receipt deserialized — Receipt #" + loaded.getReceiptNumber());

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        // === INSUFFICIENT FUNDS ===
        System.out.println("\n========== SALE #2 (insufficient funds) ==========");
        Map<Product, Integer> cart2 = new HashMap<>();
        cart2.put(detergent, 3);

        try {
            shopService.sellProducts(shop, cart2, BigDecimal.valueOf(0.50), 2, 2);
        } catch (InsufficientFundsException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        // === INSUFFICIENT STOCK ===
        System.out.println("\n========== SALE #3 (insufficient stock) ==========");
        Map<Product, Integer> cart3 = new HashMap<>();
        cart3.put(butter, 999);

        try {
            shopService.sellProducts(shop, cart3, BigDecimal.valueOf(1000), 3, 1);
        } catch (InsufficientStockException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        // === EXPIRED PRODUCT ===
        System.out.println("\n========== SALE #4 (expired product) ==========");
        Map<Product, Integer> cart4 = new HashMap<>();
        cart4.put(expiredYoghurt, 1);

        try {
            shopService.sellProducts(shop, cart4, BigDecimal.valueOf(10), 4, 2);
        } catch (ExpiredProductsException e) {
            System.out.println("Caught: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        // === FINANCES ===
        System.out.println("\n========== SHOP FINANCES ==========");
        System.out.println("Expenses: " + shopService.calculateExpenses(shop));
        System.out.println("Revenue:  " + shopService.calculateRevenue(shop));
        System.out.println("Profit:   " + shopService.calculateProfit(shop));
    }
}