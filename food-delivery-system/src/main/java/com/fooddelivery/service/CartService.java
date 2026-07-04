package com.fooddelivery.service;

import com.fooddelivery.model.CartItem;
import com.fooddelivery.model.FoodItem;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 购物车服务 - 管理用户的购物车
 */
@Service
public class CartService {
    private List<CartItem> cartItems;
    
    public CartService() {
        this.cartItems = new ArrayList<>();
    }
    
    /**
     * 添加商品到购物车
     */
    public void addToCart(FoodItem foodItem, int quantity) {
        // 检查购物车中是否已有该商品
        for (CartItem item : cartItems) {
            if (item.getFoodItem().getId() == foodItem.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                System.out.println("已更新 " + foodItem.getName() + " 数量为: " + item.getQuantity());
                return;
            }
        }
        // 新商品
        cartItems.add(new CartItem(foodItem, quantity));
        System.out.println("已添加 " + foodItem.getName() + " x" + quantity + " 到购物车");
    }
    
    /**
     * 从购物车移除商品
     */
    public void removeFromCart(int foodItemId) {
        cartItems.removeIf(item -> item.getFoodItem().getId() == foodItemId);
        System.out.println("已从购物车移除商品 ID: " + foodItemId);
    }
    
    /**
     * 更新购物车中商品数量
     */
    public void updateQuantity(int foodItemId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(foodItemId);
            return;
        }
        for (CartItem item : cartItems) {
            if (item.getFoodItem().getId() == foodItemId) {
                item.setQuantity(quantity);
                System.out.println("已更新 " + item.getFoodItem().getName() + " 数量为: " + quantity);
                return;
            }
        }
        System.out.println("购物车中没有此商品");
    }
    
    /**
     * 获取购物车所有商品
     */
    public List<CartItem> getCartItems() {
        return cartItems;
    }
    
    /**
     * 计算购物车总价
     */
    public double getTotalPrice() {
        return cartItems.stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }
    
    /**
     * 获取购物车商品数量
     */
    public int getItemCount() {
        return cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
    
    /**
     * 清空购物车
     */
    public void clearCart() {
        cartItems.clear();
    }
    
    /**
     * 购物车是否为空
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
    
    /**
     * 显示购物车内容
     */
    public void displayCart() {
        if (cartItems.isEmpty()) {
            System.out.println("\n🛒 购物车是空的");
            return;
        }
        System.out.println("\n========== 🛒 购物车 ==========");
        System.out.println("商品名称              数量   小计");
        System.out.println("--------------------------------");
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            System.out.printf("%d. %s\n", i + 1, item);
        }
        System.out.println("--------------------------------");
        System.out.printf("总计: %d 件商品  ¥%.2f\n", getItemCount(), getTotalPrice());
        System.out.println("================================\n");
    }
}
