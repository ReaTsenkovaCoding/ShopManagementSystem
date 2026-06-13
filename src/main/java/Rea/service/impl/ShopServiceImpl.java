package Rea.service.impl;

import Rea.data.*;
import Rea.exceptions.ExpiredProductsException;
import Rea.exceptions.InsufficientFundsException;
import Rea.exceptions.InsufficientStockException;
import Rea.service.ProductService;
import Rea.service.ReceiptService;
import Rea.service.ShopService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShopServiceImpl implements ShopService {

    private final ProductService productService = new ProductServiceImpl();
    private final ReceiptService receiptService = new ReceiptServiceImpl();

    @Override
    public Receipt sellProducts(Shop shop, Map<Product, Integer> cart, BigDecimal customerMoney, int receiptNumber, int registerNumber) throws InsufficientStockException, InsufficientFundsException, ExpiredProductsException {

        List<ReceiptItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        //validate everything first before changing any stock
        for(Map.Entry<Product, Integer> entry : cart.entrySet()){
            Product product = entry.getKey();
            int quantity = entry.getValue();

            if(productService.isExpired(product)){
                throw new ExpiredProductsException("Product '" + product.getName() + "' is expired and cannot be sold.");
            }

            if(!productService.hasEnoughStock(product, quantity)){
                throw new InsufficientStockException("Not enough stock for '" + product.getName() + "'. Available: " + product.getQuantity() + ", Requested: " + quantity);
            }

            BigDecimal sellingPrice = productService.calculateSellingPrice(product);
            BigDecimal itemTotal = sellingPrice.multiply(BigDecimal.valueOf(quantity));
            total = total.add(itemTotal);

        }

        //check if customer has enough money
        if(customerMoney.compareTo(total) < 0){
            throw new InsufficientFundsException("InsufficientFunds. Required: " + total + ", Provided: " + customerMoney);
        }

        //all checks passed, now reduce stock and build receipt (sell the products)
        for(Map.Entry<Product, Integer> entry : cart.entrySet()){
            Product product = entry.getKey();
            int quantity = entry.getValue();

            BigDecimal sellingPrice = productService.calculateSellingPrice(product);
            productService.reduceStock(product, quantity);
            shop.getSoldProducts().add(product);
            items.add(new ReceiptItem(product.getName(), sellingPrice, quantity));
        }
        Cashier cashier = shop.getCashRegisters().stream()
                .filter(r -> r.getRegisterNumber() == registerNumber)
                .map(CashRegister::getCashier)
                .findFirst()
                .orElse(shop.getCashiers().get(0));
        Receipt receipt = receiptService.createReceipt(receiptNumber, cashier, items);
        shop.getReceipts().add(receipt);
        return  receipt;
    }

    @Override
    public BigDecimal calculateExpenses(Shop shop) {
        BigDecimal salaries = BigDecimal.ZERO;
        for(Cashier cashier : shop.getCashiers()){
            salaries = salaries.add(cashier.getMonthlySalary());
        }

        BigDecimal supplyCosts = BigDecimal.ZERO;
        for(Product product : shop.getInventory()){
            supplyCosts = supplyCosts.add(product.getSupplyPrice().multiply(BigDecimal.valueOf(product.getQuantity())));
        }
        return salaries.add(supplyCosts);
    }

    @Override
    public BigDecimal calculateRevenue(Shop shop) {
        BigDecimal revenue= BigDecimal.ZERO;
        for(Receipt receipt : shop.getReceipts()) {
            revenue = revenue.add(receipt.getTotalAmount());
        }
        return revenue;
    }

    @Override
    public BigDecimal calculateProfit(Shop shop) {
        return calculateRevenue(shop).subtract(calculateExpenses(shop));
    }
}
