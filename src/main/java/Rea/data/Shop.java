package Rea.data;

import java.util.ArrayList;
import java.util.List;

public class Shop {
    private String name;
    private List<Cashier> cashiers;
    private List<Product> inventory;
    private List<Product> soldProducts;
    private List<Receipt> receipts;
    private List<CashRegister> cashRegisters;

    public Shop(String name) {
        this.name = name;
        this.cashiers = new ArrayList<>();
        this.inventory = new ArrayList<>();
        this.soldProducts = new ArrayList<>();
        this.receipts = new ArrayList<>();
        this.cashRegisters = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Cashier> getCashiers() {
        return cashiers;
    }

    public List<Product> getInventory() {
        return inventory;
    }

    public List<Product> getSoldProducts() {
        return soldProducts;
    }

    public List<Receipt> getReceipts() {
        return receipts;
    }

    public List<CashRegister> getCashRegisters() {
        return cashRegisters;
    }

    @Override
    public String toString() {
        return "Shop{" +
                "name='" + name + '\'' +
                ", cashiers=" + cashiers +
                ", inventory=" + inventory +
                ", soldProducts=" + soldProducts +
                ", receipts=" + receipts +
                ", cashRegisters=" + cashRegisters +
                '}';
    }
}
