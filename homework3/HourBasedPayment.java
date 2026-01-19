
package com.mycompany.homework3;

public class HourBasedPayment implements Payment {
    private double eurosPerHour;
    private double hours;
    
    public HourBasedPayment() {
        this.eurosPerHour = 0.0;
        this.hours = 0.0;
    }
    
    public double getEurosPerHour() {
        return this.eurosPerHour;
    }
    
    public void setEurosPerHour(double eurosPerHour) {
        if (eurosPerHour > 0.0) {
            this.eurosPerHour = eurosPerHour;
        }
    }
    
    public double getHours() {
        return this.hours;
    }
    
    public void setHours(double hours) {
        if (hours > 0.0) {
            this.hours = hours;
        }
    }
    
    @Override
    public double calculatePayment() {
        return this.eurosPerHour * this.hours;
    }
}
