package Rea.service.impl;

import Rea.data.Product;
import Rea.data.ProductCategory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceImplTest {

    private ProductServiceImpl productService;
    private Product foodProduct;
    private Product nonFoodProduct;
    private Product expiredProduct;
    private Product nearExpiryProduct;


    @BeforeEach
    void setUp() {
        this.productService = new ProductServiceImpl();
        this.foodProduct = new Product("Brеad", BigDecimal.valueOf(1.00), ProductCategory.FOOD, LocalDate.now().plusDays(30), 10);
        this.nonFoodProduct = new Product("Shampoo", BigDecimal.valueOf(5.00), ProductCategory.NON_FOOD, LocalDate.now().plusDays(300), 20);
        this.expiredProduct = new Product("Milk", BigDecimal.valueOf(1.50), ProductCategory.FOOD, LocalDate.now().minusDays(1), 10);
        this.nearExpiryProduct = new Product("Yoghurt", BigDecimal.valueOf(2.00), ProductCategory.FOOD, LocalDate.now().plusDays(3),5);
    }

    // ======================== isExpired() ========================

    @Test
    void whenProductIsExpired_then_returnTrue() {
        Assertions.assertTrue(this.productService.isExpired(expiredProduct));
    }

    @Test
    void whenProductIsNotExpired_then_returnFalse() {
        Assertions.assertFalse(this.productService.isExpired(foodProduct));
    }

    @Test
    void when_productExpiresExactlyToday_then_isNotExpired() {
        Product todayProduct = new Product("Today", BigDecimal.valueOf(1.00), ProductCategory.FOOD, LocalDate.now(), 5);
        Assertions.assertFalse(this.productService.isExpired(todayProduct));
    }

    // ==================== hasEnoughStock() ====================

    @Test
    void when_stockIsSufficient_then_returnTrue() {
        Assertions.assertTrue(this.productService.hasEnoughStock(foodProduct, 5));
    }

    @Test
    void when_stockIsExact_then_returnTrue() {
        Assertions.assertTrue(this.productService.hasEnoughStock(foodProduct, 10));
    }

    @Test
    void when_stockIsInsufficient_then_returnFalse() {
        Assertions.assertFalse(this.productService.hasEnoughStock(foodProduct, 100));
    }

    @Test
    void when_requestedQuantityIsZero_then_returnTrue() {
        Assertions.assertTrue(this.productService.hasEnoughStock(foodProduct, 0));
    }

    // ==================== reduceStock() ====================

    @Test
    void when_stockIsReduced_then_quantityDecreasesCorrectly() {
        this.productService.reduceStock(foodProduct, 3);
        Assertions.assertEquals(7, foodProduct.getQuantity());
    }

    @Test
    void when_allStockIsReduced_then_quantityIsZero() {
        this.productService.reduceStock(foodProduct, 10);
        Assertions.assertEquals(0, foodProduct.getQuantity());
    }

    @Test
    void when_reducedByZero_then_quantityIsUnchanged() {
        this.productService.reduceStock(foodProduct, 0);
        Assertions.assertEquals(10, foodProduct.getQuantity());
    }

    // ==================== calculateSellingPrice() ====================

    @Test
    void when_productIsExpired_then_sellingPriceIsZero() {
        BigDecimal result = this.productService.calculateSellingPrice(expiredProduct);
        Assertions.assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }

    @Test
    void when_productIsFood_then_twentyPercentMarkupIsApplied() {
        // 1.00 + 20% = 1.20
        BigDecimal result = this.productService.calculateSellingPrice(foodProduct);
        Assertions.assertEquals(0, BigDecimal.valueOf(1.20).compareTo(result));
    }

    @Test
    void when_productIsNonFood_then_fortyPercentMarkupIsApplied() {
        // 5.00 + 40% = 7.00
        BigDecimal result = this.productService.calculateSellingPrice(nonFoodProduct);
        Assertions.assertEquals(0, BigDecimal.valueOf(7.00).compareTo(result));
    }

    @Test
    void when_productIsNearExpiry_then_thirtyPercentDiscountIsApplied() {
        // 2.00 + 20% = 2.40, then 30% off = 1.68
        BigDecimal result = this.productService.calculateSellingPrice(nearExpiryProduct);
        Assertions.assertEquals(0, BigDecimal.valueOf(1.68).compareTo(result));
    }

    @Test
    void when_productExpiresExactlyToday_then_discountIsApplied() {
        // expires today → 0 days until expiry → discount applies
        // 1.00 + 20% = 1.20, then 30% off = 0.84
        Product todayProduct = new Product("Today", BigDecimal.valueOf(1.00), ProductCategory.FOOD, LocalDate.now(), 5);
        BigDecimal result = this.productService.calculateSellingPrice(todayProduct);
        Assertions.assertEquals(0, BigDecimal.valueOf(0.84).compareTo(result));
    }

    @Test
    void when_productExpiresInExactlySevenDays_then_noDiscountIsApplied() {
        // 7 days until expiry → condition is < 7, so no discount
        // 1.00 + 20% = 1.20
        Product sevenDaysProduct = new Product("SevenDays", BigDecimal.valueOf(1.00), ProductCategory.FOOD, LocalDate.now().plusDays(7), 5);
        BigDecimal result = this.productService.calculateSellingPrice(sevenDaysProduct);
        Assertions.assertEquals(0, BigDecimal.valueOf(1.20).compareTo(result));
    }
}