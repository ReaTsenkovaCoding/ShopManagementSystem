package Rea.service.impl;

import Rea.data.*;
import Rea.exceptions.ExpiredProductsException;
import Rea.exceptions.InsufficientFundsException;
import Rea.exceptions.InsufficientStockException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ShopServiceImplTest {

    private ShopServiceImpl shopService;
    private Shop shop;
    private Cashier cashier;
    private Product foodProduct;
    private Product nonFoodProduct;
    private Product expiredProduct;

    @BeforeEach
    void setup() {
        this.shopService = new ShopServiceImpl();
        this.shop = new Shop("Test Shop");

        this.cashier = new Cashier("Ivan Ivanov", BigDecimal.valueOf(1500));
        this.shop.getCashiers().add(cashier);
        this.shop.getCashRegisters().add(new CashRegister(1, cashier));

        this.foodProduct = new Product("Bread", BigDecimal.valueOf(1.00),
                ProductCategory.FOOD, LocalDate.now().plusDays(30), 10);

        this.nonFoodProduct = new Product("Shampoo", BigDecimal.valueOf(5.00),
                ProductCategory.NON_FOOD, LocalDate.now().plusDays(300), 20);

        this.expiredProduct = new Product("Milk", BigDecimal.valueOf(1.50),
                ProductCategory.FOOD, LocalDate.now().minusDays(1), 10);

        this.shop.getInventory().add(foodProduct);
        this.shop.getInventory().add(nonFoodProduct);
        this.shop.getInventory().add(expiredProduct);
    }

    // ==================== sellProducts() ====================

    @Test
    void when_saleIsSuccessful_then_receiptIsReturned() throws Exception {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 2);

        Receipt receipt = this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1);
        Assertions.assertNotNull(receipt);
    }

    @Test
    void when_productIsExpired_then_ExpiredProductsExceptionIsThrown() {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(expiredProduct, 1);

        Assertions.assertThrows(ExpiredProductsException.class, () ->
                this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1));
    }

    @Test
    void when_stockIsInsufficient_then_InsufficientStockExceptionIsThrown() {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 100);

        Assertions.assertThrows(InsufficientStockException.class, () ->
                this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(1000), 1, 1));
    }

    @Test
    void when_customerMoneyIsInsufficient_then_InsufficientFundsExceptionIsThrown() {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 2);

        Assertions.assertThrows(InsufficientFundsException.class, () ->
                this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(0.01), 1, 1));
    }

    // ==================== calculateExpenses() ====================

    @Test
    void when_calculatingExpenses_then_salariesAndSupplyCostsAreIncluded() {
        BigDecimal result = this.shopService.calculateExpenses(shop);
        // salary 1500 + supply costs (1.00*10 + 5.00*20 + 1.50*10) = 1500 + 125 = 1625
        Assertions.assertEquals(0, BigDecimal.valueOf(1625).compareTo(result));
    }

    // ==================== calculateRevenue() ====================

    @Test
    void when_noSalesHaveBeenMade_then_revenueIsZero() {
        BigDecimal result = this.shopService.calculateRevenue(shop);
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }

    @Test
    void when_salesHaveBeenMade_then_revenueEqualsReceiptTotals() throws Exception {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 1);

        this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1);
        BigDecimal result = this.shopService.calculateRevenue(shop);
        Assertions.assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
    }

    // ==================== calculateProfit() ====================

    @Test
    void when_calculatingProfit_then_profitEqualsRevenueMinusExpenses() throws Exception {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 1);

        this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1);

        BigDecimal expenses = this.shopService.calculateExpenses(shop);
        BigDecimal revenue = this.shopService.calculateRevenue(shop);
        BigDecimal expectedProfit = revenue.subtract(expenses);
        BigDecimal actualProfit = this.shopService.calculateProfit(shop);

        Assertions.assertEquals(0, expectedProfit.compareTo(actualProfit));
    }

    // ==================== sellProducts() side effects ====================

    @Test
    void when_saleIsSuccessful_then_stockIsReduced() throws Exception {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 3);

        this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1);

        Assertions.assertEquals(7, foodProduct.getQuantity());
    }

    @Test
    void when_saleIsSuccessful_then_receiptIsStoredInShop() throws Exception {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 1);

        this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1);

        Assertions.assertEquals(1, shop.getReceipts().size());
    }

    @Test
    void when_saleIsSuccessful_then_productIsAddedToSoldProducts() throws Exception {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 1);

        this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1);

        Assertions.assertTrue(shop.getSoldProducts().contains(foodProduct));
    }

    @Test
    void when_saleIsSuccessful_then_receiptIsAssignedToCorrectCashier() throws Exception {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 1);

        Receipt receipt = this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(10), 1, 1);

        Assertions.assertEquals(cashier, receipt.getCashier());
    }

    @Test
    void when_cartContainsBothValidAndExpiredProducts_then_ExpiredProductsExceptionIsThrown() {
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 1);
        cart.put(expiredProduct, 1);

        Assertions.assertThrows(ExpiredProductsException.class, () ->
                this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(50), 1, 1));
    }

    @Test
    void when_exceptionIsThrown_then_stockIsNotReduced() {
        int stockBefore = foodProduct.getQuantity();
        Map<Product, Integer> cart = new HashMap<>();
        cart.put(foodProduct, 2);

        assertThrows(InsufficientFundsException.class, () ->
                this.shopService.sellProducts(shop, cart, BigDecimal.valueOf(0.01), 1, 1));

        Assertions.assertEquals(stockBefore, foodProduct.getQuantity());
    }

    // ==================== calculateRevenue() multiple sales ====================

    @Test
    void when_multipleSalesHaveBeenMade_then_revenueIsTheSumOfAllReceipts() throws Exception {
        Map<Product, Integer> firstCart = new HashMap<>();
        firstCart.put(foodProduct, 1);
        this.shopService.sellProducts(shop, firstCart, BigDecimal.valueOf(10), 1, 1);

        Map<Product, Integer> secondCart = new HashMap<>();
        secondCart.put(nonFoodProduct, 1);
        this.shopService.sellProducts(shop, secondCart, BigDecimal.valueOf(20), 2, 1);

        BigDecimal expectedRevenue = shop.getReceipts().get(0).getTotalAmount()
                .add(shop.getReceipts().get(1).getTotalAmount());

        Assertions.assertEquals(0, expectedRevenue.compareTo(this.shopService.calculateRevenue(shop)));
    }

    // ==================== calculateExpenses() edge cases ====================

    @Test
    void when_shopHasNoCashiersAndNoInventory_then_expensesAreZero() {
        Shop emptyShop = new Shop("Empty Shop");
        BigDecimal result = this.shopService.calculateExpenses(emptyShop);
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }
}