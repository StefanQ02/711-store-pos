package com.team2.pos.data.model;

/** Allowed values for SaleTransaction.paymentType. E-wallet is only recorded, not processed. */
public final class PaymentType {
    public static final String CASH = "CASH";
    public static final String E_WALLET = "E_WALLET";

    private PaymentType() {}
}
