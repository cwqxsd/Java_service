package com.fooddelivery.controller;

import com.fooddelivery.model.CartItem;
import com.fooddelivery.model.FoodItem;
import com.fooddelivery.model.User;
import com.fooddelivery.service.CartService;
import com.fooddelivery.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private FoodService foodService;

    // ========== 查看购物车 ==========

    @GetMapping
    public String viewCart(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        model.addAttribute("itemCount", cartService.getItemCount());

        // 配送费
        double deliveryFee = cartService.getTotalPrice() >= 50 ? 0 : 5;
        model.addAttribute("deliveryFee", deliveryFee);
        model.addAttribute("finalAmount", cartService.getTotalPrice() + deliveryFee);

        return "cart";
    }

    // ========== 添加到购物车 ==========

    @PostMapping("/add")
    public String addToCart(@RequestParam int foodId,
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes) {
        FoodItem food = foodService.getFoodItemById(foodId);
        if (food != null && quantity > 0) {
            cartService.addToCart(food, quantity);
            redirectAttributes.addFlashAttribute("msg",
                    "已添加 " + food.getName() + " x" + quantity + " 到购物车");
        }
        return "redirect:/food";
    }

    // ========== 更新数量 ==========

    @PostMapping("/update")
    public String updateQuantity(@RequestParam int foodId,
                                 @RequestParam int quantity,
                                 RedirectAttributes redirectAttributes) {
        cartService.updateQuantity(foodId, quantity);
        redirectAttributes.addFlashAttribute("msg", "购物车已更新");
        return "redirect:/cart";
    }

    // ========== 删除商品 ==========

    @GetMapping("/remove/{foodId}")
    public String removeFromCart(@PathVariable int foodId,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(foodId);
        redirectAttributes.addFlashAttribute("msg", "已从购物车移除");
        return "redirect:/cart";
    }

    // ========== 清空购物车 ==========

    @GetMapping("/clear")
    public String clearCart(RedirectAttributes redirectAttributes) {
        cartService.clearCart();
        redirectAttributes.addFlashAttribute("msg", "购物车已清空");
        return "redirect:/cart";
    }

    // ========== 获取购物车数量 (AJAX) ==========

    @GetMapping("/count")
    @ResponseBody
    public int getCartCount() {
        return cartService.getItemCount();
    }
}
