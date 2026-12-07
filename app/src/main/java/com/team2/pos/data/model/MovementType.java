package com.team2.pos.data.model;

/** Allowed values for StockMovement.type. */
public final class MovementType {
    public static final String IN = "IN";         // restock
    public static final String OUT = "OUT";       // sold
    public static final String ADJUST = "ADJUST"; // manual correction (needs a reason)

    private MovementType() {}
}
