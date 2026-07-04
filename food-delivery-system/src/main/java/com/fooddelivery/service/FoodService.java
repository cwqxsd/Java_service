package com.fooddelivery.service;

import org.springframework.stereotype.Service;
import com.fooddelivery.model.FoodItem;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 食品服务 - 管理菜品数据和查询
 */
 @Service
 public class FoodService {
    private List<FoodItem> foodItems;
    
    public FoodService() {
        this.foodItems = new ArrayList<>();
        initFoodItems();
    }
    
    /**
     * 初始化菜品数据
     */
    private void initFoodItems() {
        foodItems.add(new FoodItem(1, "麻辣香锅", "川菜", 38.00, "麻辣鲜香，配料丰富", "🌶️"));
        foodItems.add(new FoodItem(2, "宫保鸡丁", "川菜", 28.00, "经典川菜，花生与鸡肉的完美结合", "🐔"));
        foodItems.add(new FoodItem(3, "红烧排骨饭", "套餐", 25.00, "软烂入味的排骨配米饭", "🍖"));
        foodItems.add(new FoodItem(4, "番茄牛肉饭", "套餐", 32.00, "酸甜可口的番茄炖牛肉", "🍅"));
        foodItems.add(new FoodItem(5, "三文鱼刺身", "日料", 58.00, "新鲜进口三文鱼", "🐟"));
        foodItems.add(new FoodItem(6, "豚骨拉面", "日料", 35.00, "浓郁骨汤配上Q弹面条", "🍜"));
        foodItems.add(new FoodItem(7, "珍珠奶茶", "饮品", 15.00, "经典奶茶配上Q弹珍珠", "🧋"));
        foodItems.add(new FoodItem(8, "冰美式咖啡", "饮品", 22.00, "现磨冰美式，醒脑提神", "☕"));
        foodItems.add(new FoodItem(9, "烤肉拌饭", "韩餐", 30.00, "韩式烤肉搭配新鲜蔬菜", "🥩"));
        foodItems.add(new FoodItem(10, "炸鸡薯条", "快餐", 26.00, "外酥里嫩的炸鸡配薯条", "🍗"));
        foodItems.add(new FoodItem(11, "菠萝炒饭", "东南亚", 28.00, "泰式菠萝炒饭，风味独特", "🍍"));
        foodItems.add(new FoodItem(12, "海南鸡饭", "东南亚", 33.00, "嫩滑鸡肉配香米饭", "🐓"));
        foodItems.add(new FoodItem(13, "水煮牛肉", "川菜", 42.00, "麻辣鲜嫩的水煮牛肉", "🌶️"));
        foodItems.add(new FoodItem(14, "鸡蛋肠粉", "粤菜", 12.00, "广东传统布拉肠粉", "🥚"));
        foodItems.add(new FoodItem(15, "水果酸奶", "甜品", 18.00, "新鲜水果搭配浓稠酸奶", "🍓"));
        foodItems.add(new FoodItem(16, "抹茶蛋糕", "甜品", 24.00, "日式抹茶千层蛋糕", "🍰"));
    }
    
    /**
     * 获取所有菜品
     */
    public List<FoodItem> getAllFoodItems() {
        return foodItems;
    }
    
    /**
     * 根据ID获取菜品
     */
    public FoodItem getFoodItemById(int id) {
        return foodItems.stream()
                .filter(f -> f.getId() == id)
                .findFirst()
                .orElse(null);
    }
    
    /**
     * 根据分类筛选菜品
     */
    public List<FoodItem> getFoodItemsByCategory(String category) {
        return foodItems.stream()
                .filter(f -> f.getCategory().equals(category))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取所有菜品分类
     */
    public List<String> getAllCategories() {
        return foodItems.stream()
                .map(FoodItem::getCategory)
                .distinct()
                .collect(Collectors.toList());
    }
    
    /**
     * 按名称搜索菜品
     */
    public List<FoodItem> searchByName(String keyword) {
        return foodItems.stream()
                .filter(f -> f.getName().contains(keyword))
                .collect(Collectors.toList());
    }
    
    /**
     * 按价格范围过滤
     */
    public List<FoodItem> filterByPriceRange(double minPrice, double maxPrice) {
        return foodItems.stream()
                .filter(f -> f.getPrice() >= minPrice && f.getPrice() <= maxPrice)
                .collect(Collectors.toList());
    }
}
