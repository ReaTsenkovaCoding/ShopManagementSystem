package Rea.service.impl;

import Rea.data.Product;
import Rea.data.ProductCategory;
import Rea.service.ProductService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ProductServiceImpl implements ProductService {
    @Override
    public BigDecimal calculateSellingPrice(Product product) {
        if (isExpired(product)) return BigDecimal.ZERO;

        BigDecimal basePrice = product.getSupplyPrice();
        BigDecimal markup;

        if(product.getCategory() == ProductCategory.FOOD){
            markup = BigDecimal.valueOf(0.20);
        }
        else {
            markup = BigDecimal.valueOf(0.40);
        }

        BigDecimal priceWithMarkup = basePrice.add(basePrice.multiply(markup));
        LocalDate today = LocalDate.now();
        long daysUntilExpiration = today.until(product.getExpirationDate(), ChronoUnit.DAYS);

        if (daysUntilExpiration < 7 && daysUntilExpiration >= 0){
            BigDecimal discount = BigDecimal.valueOf(0.30); //30% off
            BigDecimal discountAmount = priceWithMarkup.multiply(discount);
            return priceWithMarkup.subtract(discountAmount);
        }
        return priceWithMarkup.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean isExpired(Product product) {
        LocalDate today = LocalDate.now();
        return today.isAfter(product.getExpirationDate());
    }

    @Override
    public boolean hasEnoughStock(Product product, int requestedQuantity) {
        return product.getQuantity() >= requestedQuantity;
    }

    @Override
    public void reduceStock(Product product, int quantity) {
        int newQuantity = product.getQuantity() - quantity;
        product.setQuantity(newQuantity);
    }
}
