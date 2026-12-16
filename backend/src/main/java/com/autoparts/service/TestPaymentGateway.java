package com.autoparts.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

/** A fake payment gateway for testing. It always approves and returns a "TEST-" transaction id. */
@Service
public class TestPaymentGateway implements PaymentGateway {

    @Override
    public PaymentResult charge(BigDecimal amount, String orderReference) {
        String transactionId = "TEST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new PaymentResult(true, transactionId, "Test payment approved for " + orderReference);
    }
}
