package com.fooddelivery.controller;

import com.fooddelivery.model.FoodItem;
import com.fooddelivery.model.User;
import com.fooddelivery.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/food")
public class FoodController {

    @Autowired
    private FoodService foodService;

    // ========== 菜品浏览首页 ==========

    @GetMapping
    public String foodMenu(@RequestParam(required = false) String category,
                           @RequestParam(required = false) String search,
                           Model model,
                           HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<FoodItem> items;
        if (search != null && !search.isEmpty()) {
            items = foodService.searchByName(search);
            model.addAttribute("searchKeyword", search);
        } else if (category != null && !category.isEmpty()) {
            items = foodService.getFoodItemsByCategory(category);
            model.addAttribute("activeCategory", category);
        } else {
            items = foodService.getAllFoodItems();
        }

        model.addAttribute("user", user);
        model.addAttribute("foodItems", items);
        model.addAttribute("categories", foodService.getAllCategories());
        return "food";
    }

    // ========== 菜品详情 ==========

    @GetMapping("/detail/{id}")
    @ResponseBody
    public FoodItem getFoodDetail(@PathVariable int id) {
        return foodService.getFoodItemById(id);
    }
}
