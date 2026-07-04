package com.fooddelivery.model;

import java.io.Serializable;

/**
 * 购物车项目
 */
public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private FoodItem foodItem;
    private int quantity;
    
    public CartItem(FoodItem foodItem, int quantity) {
        this.foodItem = foodItem;
        this.quantity = quantity;
    }
    
    public FoodItem getFoodItem() {
        return foodItem;
    }
    
    public void setFoodItem(FoodItem foodItem) {
        this.foodItem = foodItem;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public double getSubtotal() {
        return foodItem.getPrice() * quantity;
    }
    
    @Override
    public String toString() {
        return String.format("%-20s x%-3d  ¥%-8.2f", 
                foodItem.getName(), quantity, getSubtotal());
    }
}
