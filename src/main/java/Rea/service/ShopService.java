package Rea.service;

import Rea.data.Product;
import Rea.data.Receipt;
import Rea.data.Shop;
import Rea.exceptions.ExpiredProductsException;
import Rea.exceptions.InsufficientFundsException;
import Rea.exceptions.InsufficientStockException;

import java.math.BigDecimal;
import java.util.Map;

public interface ShopService {

    Receipt sellProducts(Shop shop, Map<Product, Integer> cart, BigDecimal customerMoney, int receiptNumber, int registerNumber)
            throws InsufficientStockException, InsufficientFundsException, ExpiredProductsException;
    BigDecimal calculateExpenses(Shop shop);
    BigDecimal calculateRevenue(Shop shop);
    BigDecimal calculateProfit(Shop shop);

}
