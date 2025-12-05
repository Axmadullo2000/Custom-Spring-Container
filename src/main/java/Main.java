import context.MyAnnotationConfigApplicationContext;
import context.MyApplicationContext;

import service.OrderService;
import service.PaymentService;


public class Main {
    public static void main(String[] args) {
        MyApplicationContext ctx = new MyAnnotationConfigApplicationContext();

        PaymentService paymentService = ctx.getBean(PaymentService.class);
        PaymentService paymentService2 = ctx.getBean("paymentService");
        PaymentService paymentService3 = (PaymentService) ctx.getBean("paymentService", PaymentService.class);

        paymentService.processPayment();

        OrderService orderService = ctx.getBean(OrderService.class);
        orderService.checkout();

    }
}
