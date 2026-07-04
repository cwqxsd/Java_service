package com.fooddelivery.ui;

import com.fooddelivery.model.FoodItem;
import com.fooddelivery.model.User;
import com.fooddelivery.service.AuthService;
import com.fooddelivery.service.CartService;
import com.fooddelivery.service.FoodService;
import com.fooddelivery.service.PaymentService;

import java.util.List;
import java.util.Scanner;

/**
 * 外卖系统主程序 - 控制台交互界面
 */
public class MainApp {
    private Scanner scanner;
    private AuthService authService;
    private FoodService foodService;
    private CartService cartService;
    private PaymentService paymentService;
    private User currentUser;

    public MainApp() {
        this.scanner = new Scanner(System.in);
        this.authService = new AuthService();
        this.foodService = new FoodService();
        this.cartService = new CartService();
        this.paymentService = new PaymentService();
    }
    
    public static void main(String[] args) {
        MainApp app = new MainApp();
        app.run();
    }
    
    public void run() {
        printBanner();
        
        while (true) {
            if (currentUser == null) {
                showAuthMenu();
            } else {
                showMainMenu();
            }
        }
    }
    
    private void printBanner() {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║        🍕  美 食 外 卖 系 统  🍕          ║");
        System.out.println("║        Food Delivery System              ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }
    
    // ========== 认证菜单 ==========
    private void showAuthMenu() {
        System.out.println("\n========== 欢迎使用美食外卖系统 ==========");
        System.out.println("1. 🔑 用户登录");
        System.out.println("2. 📝 用户注册");
        System.out.println("3. 🚪 退出系统");
        System.out.print("请选择操作 (1-3): ");
        
        int choice = getIntInput();
        switch (choice) {
            case 1:
                handleLogin();
                break;
            case 2:
                handleRegister();
                break;
            case 3:
                System.out.println("感谢使用美食外卖系统，再见！👋");
                System.exit(0);
                break;
            default:
                System.out.println("无效选择，请重新输入！");
        }
    }
    
    private void handleLogin() {
        System.out.println("\n========== 用户登录 ==========");
        System.out.print("用户名: ");
        String username = scanner.nextLine().trim();
        System.out.print("密  码: ");
        String password = scanner.nextLine().trim();
        
        User user = authService.login(username, password);
        if (user != null) {
            currentUser = user;
            System.out.println("✅ 登录成功！");
        } else {
            System.out.println("❌ 登录失败，请重试！");
        }
    }
    
    private void handleRegister() {
        System.out.println("\n========== 用户注册 ==========");
        System.out.print("用户名: ");
        String username = scanner.nextLine().trim();
        
        if (username.isEmpty()) {
            System.out.println("❌ 用户名不能为空！");
            return;
        }
        
        System.out.print("密  码 (至少6位): ");
        String password = scanner.nextLine().trim();
        
        System.out.print("确认密码: ");
        String confirmPassword = scanner.nextLine().trim();
        
        if (!password.equals(confirmPassword)) {
            System.out.println("❌ 两次密码输入不一致！");
            return;
        }
        
        System.out.print("手机号: ");
        String phone = scanner.nextLine().trim();
        
        System.out.print("送餐地址: ");
        String address = scanner.nextLine().trim();
        
        if (authService.register(username, password, phone, address)) {
            System.out.println("✅ 注册成功！请登录。");
        }
    }
    
    // ========== 主菜单 ==========
    private void showMainMenu() {
        System.out.println("\n========== 主菜单 ==========");
        System.out.println("欢迎您, " + currentUser.getUsername() + "! 🎉");
        System.out.println("1. 🍽️  浏览菜品");
        System.out.println("2. 🔍 搜索菜品");
        System.out.println("3. 📂 按分类浏览");
        System.out.println("4. 🛒 查看购物车 (" + cartService.getItemCount() + "件)");
        System.out.println("5. 💰 结算支付");
        System.out.println("6. 📋 订单历史");
        System.out.println("7. 👤 个人信息");
        System.out.println("8. 🚪 退出登录");
        System.out.print("请选择操作 (1-8): ");
        
        int choice = getIntInput();
        switch (choice) {
            case 1:
                browseFoodMenu();
                break;
            case 2:
                searchFood();
                break;
            case 3:
                browseByCategory();
                break;
            case 4:
                viewCart();
                break;
            case 5:
                checkout();
                break;
            case 6:
                viewOrderHistory();
                break;
            case 7:
                viewProfile();
                break;
            case 8:
                currentUser = null;
                cartService.clearCart();
                break;
            default:
                System.out.println("无效选择，请重新输入！");
        }
    }
    
    // ========== 浏览菜品 ==========
    private void browseFoodMenu() {
        System.out.println("\n========== 🍽️  菜 品 菜 单 ==========");
        System.out.println("编号  名称               分类       价格        描述");
        System.out.println("-------------------------------------------------------");
        
        List<FoodItem> items = foodService.getAllFoodItems();
        for (FoodItem item : items) {
            System.out.printf("%-4d %s\n", item.getId(), item);
        }
        
        System.out.println("\n操作选项:");
        System.out.println("  - 输入菜品编号添加到购物车");
        System.out.println("  - 输入 0 返回主菜单");
        System.out.print("请输入: ");
        
        int foodId = getIntInput();
        if (foodId == 0) return;
        
        FoodItem selectedFood = foodService.getFoodItemById(foodId);
        if (selectedFood == null) {
            System.out.println("❌ 无效的菜品编号！");
            return;
        }
        
        System.out.print("请输入数量: ");
        int quantity = getIntInput();
        if (quantity <= 0) {
            System.out.println("❌ 数量必须大于0！");
            return;
        }
        
        cartService.addToCart(selectedFood, quantity);
        
        // 继续浏览
        System.out.print("\n继续浏览菜品？(y/n): ");
        String continueChoice = scanner.nextLine().trim().toLowerCase();
        if (continueChoice.equals("y") || continueChoice.equals("yes")) {
            browseFoodMenu();
        }
    }
    
    // ========== 搜索菜品 ==========
    private void searchFood() {
        System.out.println("\n========== 🔍 搜索菜品 ==========");
        System.out.print("请输入关键词: ");
        String keyword = scanner.nextLine().trim();
        
        if (keyword.isEmpty()) {
            System.out.println("❌ 请输入搜索关键词！");
            return;
        }
        
        List<FoodItem> results = foodService.searchByName(keyword);
        if (results.isEmpty()) {
            System.out.println("未找到相关菜品 😢");
            return;
        }
        
        System.out.println("\n搜索结果:");
        System.out.println("编号  名称               分类       价格        描述");
        System.out.println("-------------------------------------------------------");
        for (FoodItem item : results) {
            System.out.printf("%-4d %s\n", item.getId(), item);
        }
        
        System.out.print("\n输入编号添加到购物车 (0返回): ");
        int foodId = getIntInput();
        if (foodId == 0) return;
        
        FoodItem selectedFood = foodService.getFoodItemById(foodId);
        if (selectedFood == null) {
            System.out.println("❌ 无效的菜品编号！");
            return;
        }
        
        System.out.print("请输入数量: ");
        int quantity = getIntInput();
        if (quantity > 0) {
            cartService.addToCart(selectedFood, quantity);
        }
    }
    
    // ========== 按分类浏览 ==========
    private void browseByCategory() {
        System.out.println("\n========== 📂 菜品分类 ==========");
        List<String> categories = foodService.getAllCategories();
        for (int i = 0; i < categories.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, categories.get(i));
        }
        
        System.out.print("请选择分类 (0返回): ");
        int choice = getIntInput();
        if (choice == 0) return;
        
        if (choice < 1 || choice > categories.size()) {
            System.out.println("❌ 无效选择！");
            return;
        }
        
        String selectedCategory = categories.get(choice - 1);
        List<FoodItem> categoryItems = foodService.getFoodItemsByCategory(selectedCategory);
        
        System.out.println("\n【" + selectedCategory + "】菜品:");
        System.out.println("编号  名称               价格        描述");
        System.out.println("-----------------------------------------------");
        for (FoodItem item : categoryItems) {
            System.out.printf("%-4d %-20s ¥%-8.2f %s\n", 
                    item.getId(), item.getName(), item.getPrice(), item.getDescription());
        }
        
        System.out.print("\n输入编号添加到购物车 (0返回): ");
        int foodId = getIntInput();
        if (foodId == 0) return;
        
        FoodItem selectedFood = foodService.getFoodItemById(foodId);
        if (selectedFood != null) {
            System.out.print("请输入数量: ");
            int quantity = getIntInput();
            if (quantity > 0) {
                cartService.addToCart(selectedFood, quantity);
            }
        }
    }
    
    // ========== 购物车管理 ==========
    private void viewCart() {
        cartService.displayCart();
        
        if (cartService.isEmpty()) return;
        
        System.out.println("购物车操作:");
        System.out.println("  1. 修改商品数量");
        System.out.println("  2. 删除商品");
        System.out.println("  3. 清空购物车");
        System.out.println("  4. 去结算");
        System.out.println("  0. 返回");
        System.out.print("请选择: ");
        
        int choice = getIntInput();
        switch (choice) {
            case 1:
                System.out.print("请输入要修改的商品编号(按购物车序号): ");
                int index = getIntInput() - 1;
                List<com.fooddelivery.model.CartItem> items = cartService.getCartItems();
                if (index >= 0 && index < items.size()) {
                    System.out.print("请输入新数量: ");
                    int newQty = getIntInput();
                    cartService.updateQuantity(items.get(index).getFoodItem().getId(), newQty);
                } else {
                    System.out.println("❌ 无效序号！");
                }
                break;
            case 2:
                System.out.print("请输入要删除的商品编号(按购物车序号): ");
                int delIndex = getIntInput() - 1;
                List<com.fooddelivery.model.CartItem> cartItems = cartService.getCartItems();
                if (delIndex >= 0 && delIndex < cartItems.size()) {
                    cartService.removeFromCart(cartItems.get(delIndex).getFoodItem().getId());
                } else {
                    System.out.println("❌ 无效序号！");
                }
                break;
            case 3:
                System.out.print("确认清空购物车？(y/n): ");
                String confirm = scanner.nextLine().trim().toLowerCase();
                if (confirm.equals("y")) {
                    cartService.clearCart();
                    System.out.println("✅ 购物车已清空");
                }
                break;
            case 4:
                checkout();
                break;
        }
    }
    
    // ========== 结算支付 ==========
    private void checkout() {
        if (cartService.isEmpty()) {
            System.out.println("\n❌ 购物车为空，无法结算！");
            return;
        }
        
        User user = currentUser;
        double totalAmount = cartService.getTotalPrice();
        
        System.out.println("\n========== 💰 结 算 ==========");
        System.out.println("收货人: " + user.getUsername());
        System.out.println("送餐地址: " + user.getAddress());
        System.out.println("联系电话: " + user.getPhone());
        
        cartService.displayCart();
        
        // 配送费
        double deliveryFee = totalAmount >= 50 ? 0 : 5;
        if (deliveryFee > 0) {
            System.out.printf("配送费: ¥%.2f\n", deliveryFee);
        } else {
            System.out.println("配送费: 🎉 免配送费！（满50元免配送费）");
        }
        
        double finalAmount = totalAmount + deliveryFee;
        System.out.printf("应付总额: ¥%.2f\n", finalAmount);
        
        System.out.println("\n请选择支付方式:");
        System.out.println("  1. 💚 微信支付");
        System.out.println("  2. 💙 支付宝");
        System.out.println("  3. 💳 银行卡支付");
        System.out.println("  0. 取消");
        System.out.print("请选择: ");
        
        int choice = getIntInput();
        boolean paymentSuccess = false;
        
        switch (choice) {
            case 1:
                paymentSuccess = paymentService.wechatPay(
                        user.getUsername(), cartService.getCartItems(), finalAmount);
                break;
            case 2:
                paymentSuccess = paymentService.alipayPay(
                        user.getUsername(), cartService.getCartItems(), finalAmount);
                break;
            case 3:
                System.out.print("请输入银行卡号: ");
                String cardNumber = scanner.nextLine().trim();
                paymentSuccess = paymentService.bankCardPay(
                        user.getUsername(), cartService.getCartItems(), finalAmount, cardNumber);
                break;
            case 0:
                System.out.println("已取消支付");
                return;
            default:
                System.out.println("❌ 无效选择！");
                return;
        }
        
        if (paymentSuccess) {
            System.out.println("\n🎉 订单已生成，预计30分钟内送达！");
            cartService.clearCart();
        }
    }
    
    // ========== 订单历史 ==========
    private void viewOrderHistory() {
        User user = currentUser;
        paymentService.displayOrderHistory(user.getUsername());
    }
    
    // ========== 个人信息 ==========
    private void viewProfile() {
        User user = currentUser;
        System.out.println("\n========== 👤 个人信息 ==========");
        System.out.println("用户名: " + user.getUsername());
        System.out.println("手机号: " + user.getPhone());
        System.out.println("送餐地址: " + user.getAddress());
        System.out.println("==================================");
    }
    
    // ========== 辅助方法 ==========
    private int getIntInput() {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("请输入有效数字: ");
            }
        }
    }
}
