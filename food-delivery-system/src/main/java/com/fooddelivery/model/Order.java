package com.fooddelivery.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 订单模型类
 */
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String orderId;
    private String username;
    private List<CartItem> items;
    private double totalAmount;
    private String status;
    private Date orderTime;
    private String paymentMethod;
    
    public Order() {
        this.items = new ArrayList<>();
        this.orderTime = new Date();
        this.status = "待支付";
    }
    
    public Order(String orderId, String username, List<CartItem> items, 
                 double totalAmount, String paymentMethod) {
        this.orderId = orderId;
        this.username = username;
        this.items = items;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.orderTime = new Date();
        this.status = "已支付";
    }
    
    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public List<CartItem> getItems() {
        return items;
    }
    
    public void setItems(List<CartItem> items) {
        this.items = items;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getOrderTime() {
        return orderTime;
    }
    
    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== 订单详情 ==========\n");
        sb.append("订单号: ").append(orderId).append("\n");
        sb.append("用户名: ").append(username).append("\n");
        sb.append("下单时间: ").append(orderTime).append("\n");
        sb.append("支付方式: ").append(paymentMethod).append("\n");
        sb.append("状态: ").append(status).append("\n");
        sb.append("\n--- 订单商品 ---\n");
        for (CartItem item : items) {
            sb.append(item.toString()).append("\n");
        }
        sb.append("\n合计: ¥").append(String.format("%.2f", totalAmount)).append("\n");
        sb.append("================================\n");
        return sb.toString();
    }
}
