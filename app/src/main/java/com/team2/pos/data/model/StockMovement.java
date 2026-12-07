package com.team2.pos.data.model;

/** Table: stock_movements (audit trail of every stock change). */
public class StockMovement {
    public long movementId;
    public long productId;
    public String type;   // see MovementType
    public int quantity;
    public String reason;
    public long userId;
    public long dateTime; // epoch millis
}
