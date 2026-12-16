package com.autoparts.entity;

/** Basic order tracking: PLACED -> CONFIRMED -> SHIPPED -> DELIVERED (or CANCELLED). */
public enum OrderStatus {
    PLACED,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
