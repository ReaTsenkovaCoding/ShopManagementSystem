package Rea.data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

public class Cashier implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final UUID id;
    private String name;
    private BigDecimal monthlySalary;

    public Cashier(String name, BigDecimal monthlySalary) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.monthlySalary = monthlySalary;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(BigDecimal monthlySalary) {
        this.monthlySalary = monthlySalary;
    }

    @Override
    public String toString() {
        return "Cashier{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", monthlySalary=" + monthlySalary +
                '}';
    }
}