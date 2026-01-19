
package com.mycompany.homework3;

public class MonthlyPayment implements Payment {
    
    private double salary;

    public MonthlyPayment() {
        this.salary = 0.0;
    }

    public double getSalary() {
        return this.salary;
    }

    public void setSalary(double salary) {
        if (salary > 0.0) {
            this.salary = salary;
        }
    }

    @Override
    public double calculatePayment() {
        return this.salary;
    }
}
