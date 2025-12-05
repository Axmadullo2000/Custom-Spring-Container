package service;

import annotations.MyAutowired;
import annotations.MyComponent;
import repository.PaymentRepository;


@MyComponent
public class PaymentService {
    @MyAutowired
    private PaymentRepository paymentRepository;

    public void processPayment() {
        System.out.println("Processing payment...");
        paymentRepository.save();
    }

    public PaymentRepository getPaymentRepository() {
        return paymentRepository;
    }
}
