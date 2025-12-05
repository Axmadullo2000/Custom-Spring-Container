package repository;

import annotations.MyComponent;

@MyComponent
public class PaymentRepository {

    public void save() {
        System.out.println("Payment saved to database");
    }
}
