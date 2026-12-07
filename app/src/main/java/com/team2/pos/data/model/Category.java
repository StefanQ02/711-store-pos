package com.team2.pos.data.model;

/** Table: categories */
public class Category {
    public long categoryId;
    public String categoryName;

    public Category() {}

    public Category(long categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }
}
