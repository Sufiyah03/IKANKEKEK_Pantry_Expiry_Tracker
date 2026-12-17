package com.example.pantry;

public class Item {
    public long id;
    public long categoryId;
    public String categoryName;
    public String name;
    public int quantity;
    public String unit;
    public String storage;
    public String expiryDate;   // YYYY-MM-DD
    public String status;       // IN_STOCK / USED / DISCARDED
    public int daysLeft;        // calculated in SQL (negative = expired)
}