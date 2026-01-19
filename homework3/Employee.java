
package com.mycompany.homework3;

public abstract class Employee extends Person implements Payment {
    private String empId;
    private int startYear;
    private Payment payment;
    
    public Employee(String lname, String fname) {
        super(lname, fname);
        this.empId = getEmployeeIdString() + getRandomId(ConstantValues.MIN_EMP_ID, ConstantValues.MAX_EMP_ID);
        this.startYear = java.time.Year.now().getValue();
        this.payment = null;
    }
    
    public String getIdString() {
        return this.empId;
    }

    public int getStartYear() {
        return this.startYear;
    }

    public void setStartYear(final int startYear) {
        int currentYear = java.time.Year.now().getValue();
        if (startYear > 2000 && startYear <= currentYear) {
            this.startYear = startYear;
        }
    }

    public Payment getPayment() {
        return this.payment;
    }

    public void setPayment(Payment payment) {
        if (payment != null) {
            this.payment = payment;
        }
    }

    @Override
    public double calculatePayment() {
        return (this.payment != null) ? this.payment.calculatePayment() : 0.0;
    }

    protected abstract String getEmployeeIdString();
}
