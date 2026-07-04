package com.fooddelivery.service;

import com.fooddelivery.model.CartItem;
import com.fooddelivery.model.Order;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 支付服务 - 处理支付和订单管理
 */
@Service
public class PaymentService {
    private List<Order> orders;
    private SimpleDateFormat sdf;
    
    public PaymentService() {
        this.orders = new ArrayList<>();
        this.sdf = new SimpleDateFormat("yyyyMMddHHmmss");
    }
    
    /**
     * 微信支付
     */
    public boolean wechatPay(String username, List<CartItem> cartItems, double amount) {
        System.out.println("\n💳 正在调起微信支付...");
        System.out.println("支付金额: ¥" + String.format("%.2f", amount));
        
        // 模拟支付过程
        try {
            System.out.print("处理中");
            for (int i = 0; i < 5; i++) {
                Thread.sleep(300);
                System.out.print(".");
            }
            System.out.println();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 生成订单
        String orderId = generateOrderId();
        Order order = new Order(orderId, username, new ArrayList<>(cartItems), amount, "微信支付");
        order.setStatus("已支付");
        orders.add(order);
        
        System.out.println("✅ 微信支付成功！");
        System.out.println("订单号: " + orderId);
        return true;
    }
    
    /**
     * 支付宝支付
     */
    public boolean alipayPay(String username, List<CartItem> cartItems, double amount) {
        System.out.println("\n💳 正在调起支付宝支付...");
        System.out.println("支付金额: ¥" + String.format("%.2f", amount));
        
        try {
            System.out.print("跳转支付宝");
            for (int i = 0; i < 5; i++) {
                Thread.sleep(300);
                System.out.print(".");
            }
            System.out.println();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String orderId = generateOrderId();
        Order order = new Order(orderId, username, new ArrayList<>(cartItems), amount, "支付宝");
        order.setStatus("已支付");
        orders.add(order);
        
        System.out.println("✅ 支付宝支付成功！");
        System.out.println("订单号: " + orderId);
        return true;
    }
    
    /**
     * 银行卡支付
     */
    public boolean bankCardPay(String username, List<CartItem> cartItems, double amount, String cardNumber) {
        System.out.println("\n💳 正在处理银行卡支付...");
        
        // 验证卡号格式
        if (cardNumber == null || cardNumber.length() < 10) {
            System.out.println("❌ 无效的银行卡号！");
            return false;
        }
        
        String maskedCard = "****" + cardNumber.substring(Math.max(0, cardNumber.length() - 4));
        System.out.println("支付卡号: " + maskedCard);
        System.out.println("支付金额: ¥" + String.format("%.2f", amount));
        
        try {
            System.out.print("处理中");
            for (int i = 0; i < 5; i++) {
                Thread.sleep(300);
                System.out.print(".");
            }
            System.out.println();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String orderId = generateOrderId();
        Order order = new Order(orderId, username, new ArrayList<>(cartItems), amount, "银行卡支付");
        order.setStatus("已支付");
        orders.add(order);
        
        System.out.println("✅ 银行卡支付成功！");
        System.out.println("订单号: " + orderId);
        return true;
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderId() {
        String timestamp = sdf.format(new Date());
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "FD" + timestamp + uuid;
    }
    
    /**
     * 获取用户订单列表
     */
    public List<Order> getOrdersByUsername(String username) {
        List<Order> userOrders = new ArrayList<>();
        for (Order order : orders) {
            if (order.getUsername().equals(username)) {
                userOrders.add(order);
            }
        }
        return userOrders;
    }
    
    /**
     * 获取所有订单
     */
    public List<Order> getAllOrders() {
        return orders;
    }
    
    /**
     * 显示订单历史
     */
    public void displayOrderHistory(String username) {
        List<Order> userOrders = getOrdersByUsername(username);
        if (userOrders.isEmpty()) {
            System.out.println("\n📋 暂无订单记录");
            return;
        }
        
        System.out.println("\n========== 📋 订单历史 ==========");
        for (Order order : userOrders) {
            System.out.println(order);
        }
        System.out.println("==================================\n");
    }
}
