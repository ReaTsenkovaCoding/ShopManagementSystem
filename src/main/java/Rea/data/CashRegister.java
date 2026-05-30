package Rea.data;

public class CashRegister {
    private final int registerNumber;
    private Cashier cashier;

    public CashRegister(int registerNumber, Cashier cashier) {
        this.registerNumber = registerNumber;
        this.cashier = cashier;
    }

    public int getRegisterNumber() {
        return registerNumber;
    }

    public Cashier getCashier() {
        return cashier;
    }

    public void setCashier(Cashier cashier) {
        this.cashier = cashier;
    }

    @Override
    public String toString() {
        return "CashRegister{" +
                "registerNumber=" + registerNumber +
                ", cashier=" + cashier +
                '}';
    }
}
