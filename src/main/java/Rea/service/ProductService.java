package Rea.service;

import Rea.data.Product;

import java.math.BigDecimal;

public interface ProductService {
    BigDecimal calculateSellingPrice(Product product);
    boolean isExpired(Product product);
    boolean hasEnoughStock(Product product, int requestedQuantity);
    void reduceStock(Product product, int quantity);
}
