package com.autoparts.service;

import java.math.BigDecimal;

/**
 * The "payment integration structure".
 *
 * OrderService only talks to this interface, so the payment provider can be swapped
 * without touching the order logic. Right now the only implementation is
 * {@link TestPaymentGateway}, which simulates a payment (TEST MODE ONLY - no real money,
 * no real card or bank details).
 *
 * To connect a real provider later (e.g. Stripe or Razorpay in TEST mode):
 *   1. Add the provider's Java SDK to pom.xml.
 *   2. Create a new class that implements this interface and calls the provider's test API.
 *   3. Read the test secret key from an environment variable (never write it in code or GitHub).
 */
public interface PaymentGateway {

    PaymentResult charge(BigDecimal amount, String orderReference);

    record PaymentResult(boolean success, String transactionId, String message) {
    }
}
