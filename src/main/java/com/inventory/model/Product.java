package com.inventory.model;

import java.io.Serializable;

/**
 * Product JavaBean - represents a single inventory item.
 * Implements Serializable for object serialization storage.
 */
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    // ── Fields ──────────────────────────────────────────────────────────────
    private String id;
    private String name;
    private String category;
    private int quantity;
    private double price;

    // ── No-arg constructor (JavaBean requirement) ───────────────────────────
    public Product() {}

    // ── Full constructor ────────────────────────────────────────────────────
    public Product(String id, String name, String category, int quantity, double price) {
        this.id       = id;
        this.name     = name;
        this.category = category;
        this.quantity = quantity;
        this.price    = price;
    }

    // ── Getters & Setters ───────────────────────────────────────────────────
    public String getId()               { return id; }
    public void   setId(String id)      { this.id = id; }

    public String getName()             { return name; }
    public void   setName(String name)  { this.name = name; }

    public String getCategory()                   { return category; }
    public void   setCategory(String category)    { this.category = category; }

    public int  getQuantity()               { return quantity; }
    public void setQuantity(int quantity)   { this.quantity = quantity; }

    public double getPrice()              { return price; }
    public void   setPrice(double price)  { this.price = price; }

    // ── Computed helper ─────────────────────────────────────────────────────
    /** Returns true when stock is critically low (below threshold). */
    public boolean isLowStock()           { return quantity < 10; }

    /** Total value of this line: price × quantity. */
    public double getTotalValue()         { return price * quantity; }

    @Override
    public String toString() {
        return "Product{id='" + id + "', name='" + name + "', category='" + category
             + "', quantity=" + quantity + ", price=" + price + "}";
    }
}
