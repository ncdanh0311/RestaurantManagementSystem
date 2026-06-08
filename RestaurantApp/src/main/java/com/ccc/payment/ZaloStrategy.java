package com.ccc.payment;

import org.springframework.stereotype.Component;

@Component("ZALO_PAY")
public class ZaloStrategy implements PaymentStrategy {

    @Override
    public String pay(String orderId, long amount) {
        return orderId;
    }
}
