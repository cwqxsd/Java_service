package com.fooddelivery.controller;

import com.fooddelivery.model.Order;
import com.fooddelivery.model.User;
import com.fooddelivery.service.CartService;
import com.fooddelivery.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private CartService cartService;

    // ========== 结算页面 ==========

    @GetMapping("/checkout")
    public String checkoutPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (cartService.isEmpty()) {
            return "redirect:/cart";
        }

        model.addAttribute("user", user);
        model.addAttribute("cartItems", cartService.getCartItems());
        model.addAttribute("totalPrice", cartService.getTotalPrice());

        double deliveryFee = cartService.getTotalPrice() >= 50 ? 0 : 5;
        model.addAttribute("deliveryFee", deliveryFee);
        model.addAttribute("finalAmount", cartService.getTotalPrice() + deliveryFee);

        return "checkout";
    }

    // ========== 处理支付 ==========

    @PostMapping("/pay")
    public String pay(@RequestParam String paymentMethod,
                      @RequestParam(required = false) String cardNumber,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (cartService.isEmpty()) {
            return "redirect:/cart";
        }

        double deliveryFee = cartService.getTotalPrice() >= 50 ? 0 : 5;
        double finalAmount = cartService.getTotalPrice() + deliveryFee;

        boolean success = false;
        switch (paymentMethod) {
            case "wechat":
                success = paymentService.wechatPay(user.getUsername(),
                        cartService.getCartItems(), finalAmount);
                break;
            case "alipay":
                success = paymentService.alipayPay(user.getUsername(),
                        cartService.getCartItems(), finalAmount);
                break;
            case "bankcard":
                if (cardNumber == null || cardNumber.length() < 10) {
                    redirectAttributes.addFlashAttribute("error", "请输入有效的银行卡号！");
                    return "redirect:/order/checkout";
                }
                success = paymentService.bankCardPay(user.getUsername(),
                        cartService.getCartItems(), finalAmount, cardNumber);
                break;
            default:
                redirectAttributes.addFlashAttribute("error", "无效的支付方式！");
                return "redirect:/order/checkout";
        }

        if (success) {
            cartService.clearCart();
            redirectAttributes.addFlashAttribute("msg", "🎉 支付成功！订单已生成，预计30分钟内送达！");
        } else {
            redirectAttributes.addFlashAttribute("error", "支付失败，请重试！");
        }
        return "redirect:/order/history";
    }

    // ========== 订单历史 ==========

    @GetMapping("/history")
    public String orderHistory(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Order> orders = paymentService.getOrdersByUsername(user.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("orders", orders);
        return "orders";
    }
}
