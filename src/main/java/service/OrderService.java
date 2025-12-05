package service;

import annotations.MyAutowired;
import annotations.MyComponent;

@MyComponent
public class OrderService {
    @MyAutowired
    private PaymentService paymentService;

    public void checkout() {
        System.out.println("Checking out");
        paymentService.processPayment();
        System.out.println("Checking out");
    }

}
