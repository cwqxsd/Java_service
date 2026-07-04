package com.fooddelivery.web;

import com.fooddelivery.model.*;
import com.fooddelivery.service.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class WebServer {
    private static AuthService authService = new AuthService();
    private static FoodService foodService = new FoodService();
    private static CartService cartService = new CartService();
    private static PaymentService paymentService = new PaymentService();
    private static Map<String, CartService> userCarts = new HashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/foods", new FoodsHandler());
        server.createContext("/api/cart", new CartHandler());
        server.createContext("/api/pay", new PayHandler());
        server.createContext("/api/orders", new OrdersHandler());
        server.createContext("/api/logout", new LogoutHandler());
        
        server.setExecutor(null);
        server.start();
        System.out.println("🍕 美食外卖系统 Web版 已启动！");
        System.out.println("请打开浏览器访问: http://localhost:8080");
    }

    private static CartService getCart(String username) {
        return userCarts.computeIfAbsent(username, k -> new CartService());
    }

    static class StaticFileHandler implements HttpHandler {
        private static final Map<String, String> MIME_TYPES = new HashMap<>();
        static {
            MIME_TYPES.put(".html", "text/html; charset=utf-8");
            MIME_TYPES.put(".css", "text/css; charset=utf-8");
            MIME_TYPES.put(".js", "application/javascript; charset=utf-8");
            MIME_TYPES.put(".json", "application/json; charset=utf-8");
            MIME_TYPES.put(".png", "image/png");
            MIME_TYPES.put(".jpg", "image/jpeg");
            MIME_TYPES.put(".ico", "image/x-icon");
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            
            File file = new File("web" + path);
            if (file.exists() && !file.isDirectory()) {
                String ext = path.substring(path.lastIndexOf('.'));
                exchange.getResponseHeaders().set("Content-Type",
                        MIME_TYPES.getOrDefault(ext, "text/plain; charset=utf-8"));
                exchange.sendResponseHeaders(200, file.length());
                Files.copy(file.toPath(), exchange.getResponseBody());
                exchange.getResponseBody().close();
            } else {
                String msg = "404 Not Found";
                exchange.sendResponseHeaders(404, msg.length());
                exchange.getResponseBody().write(msg.getBytes());
                exchange.getResponseBody().close();
            }
        }
    }

    private static Map<String, String> parseFormData(String body) {
        Map<String, String> params = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                params.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return params;
    }

    private static void sendJson(HttpExchange exchange, int code, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] resp = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, resp.length);
        exchange.getResponseBody().write(resp);
        exchange.getResponseBody().close();
    }

    private static String toJson(Object obj) {
        if (obj == null) return "{}";
        if (obj instanceof String) return "\"" + obj + "\"";
        if (obj instanceof Number) return obj.toString();
        if (obj instanceof Boolean) return obj.toString();
        
        if (obj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) obj;
            return "{" + map.entrySet().stream()
                    .map(e -> "\"" + e.getKey() + "\":" + toJson(e.getValue()))
                    .collect(Collectors.joining(",")) + "}";
        }
        if (obj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Object> list = (List<Object>) obj;
            return "[" + list.stream().map(WebServer::toJson).collect(Collectors.joining(",")) + "]";
        }
        return "\"" + obj.toString().replace("\"", "\\\"") + "\"";
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> params = parseFormData(body);
            User user = authService.login(params.get("username"), params.get("password"));
            boolean ok = (user != null);
            sendJson(exchange, 200, "{\"success\":" + ok + ",\"username\":" + 
                    toJson(user != null ? user.getUsername() : "") + ",\"phone\":" +
                    toJson(user != null ? user.getPhone() : "") + ",\"address\":" +
                    toJson(user != null ? user.getAddress() : "") + "}");
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> params = parseFormData(body);
            boolean ok = authService.register(params.get("username"), params.get("password"),
                    params.get("phone"), params.get("address"));
            sendJson(exchange, 200, "{\"success\":" + ok + "}");
        }
    }

    static class FoodsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            List<FoodItem> foods = foodService.getAllFoodItems();
            if (query != null && query.contains("category=")) {
                String cat = query.split("=")[1];
                foods = foodService.getFoodItemsByCategory(URLDecoder.decode(cat, StandardCharsets.UTF_8));
            }
            List<Object> result = new ArrayList<>();
            for (FoodItem f : foods) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", f.getId());
                item.put("name", f.getName());
                item.put("category", f.getCategory());
                item.put("price", f.getPrice());
                item.put("description", f.getDescription());
                result.add(item);
            }
            sendJson(exchange, 200, toJson(result));
        }
    }

    static class CartHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            String query = exchange.getRequestURI().getQuery();
            String username = null;
            if (query != null) {
                for (String p : query.split("&")) {
                    if (p.startsWith("user=")) username = p.substring(5);
                }
            }
            if (username == null) {
                sendJson(exchange, 400, "{\"error\":\"no user\"}");
                return;
            }
            CartService cart = getCart(username);
            
            if ("GET".equals(method)) {
                List<Object> items = new ArrayList<>();
                for (CartItem ci : cart.getCartItems()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", ci.getFoodItem().getId());
                    item.put("name", ci.getFoodItem().getName());
                    item.put("price", ci.getFoodItem().getPrice());
                    item.put("quantity", ci.getQuantity());
                    item.put("subtotal", ci.getSubtotal());
                    items.add(item);
                }
                Map<String, Object> resp = new HashMap<>();
                resp.put("items", items);
                resp.put("total", cart.getTotalPrice());
                resp.put("count", cart.getItemCount());
                sendJson(exchange, 200, toJson(resp));
            } else if ("POST".equals(method)) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> params = parseFormData(body);
                int foodId = Integer.parseInt(params.get("foodId"));
                int qty = Integer.parseInt(params.get("quantity"));
                FoodItem food = foodService.getFoodItemById(foodId);
                if (food != null) {
                    cart.addToCart(food, qty);
                    sendJson(exchange, 200, "{\"success\":true}");
                } else {
                    sendJson(exchange, 404, "{\"success\":false}");
                }
            } else if ("DELETE".equals(method)) {
                if (query != null) {
                    for (String p : query.split("&")) {
                        if (p.startsWith("foodId=")) {
                            cart.removeFromCart(Integer.parseInt(p.substring(7)));
                        }
                    }
                }
                sendJson(exchange, 200, "{\"success\":true}");
            } else if ("PUT".equals(method)) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> params = parseFormData(body);
                int foodId = Integer.parseInt(params.get("foodId"));
                int qty = Integer.parseInt(params.get("quantity"));
                cart.updateQuantity(foodId, qty);
                sendJson(exchange, 200, "{\"success\":true}");
            }
        }
    }

    static class PayHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> params = parseFormData(body);
            String username = params.get("username");
            String method = params.get("method");
            CartService cart = getCart(username);
            double amount = cart.getTotalPrice() + (cart.getTotalPrice() >= 50 ? 0 : 5);
            
            boolean ok = false;
            switch (method) {
                case "wechat":
                    ok = paymentService.wechatPay(username, cart.getCartItems(), amount);
                    break;
                case "alipay":
                    ok = paymentService.alipayPay(username, cart.getCartItems(), amount);
                    break;
                case "bank":
                    ok = paymentService.bankCardPay(username, cart.getCartItems(), amount,
                            params.getOrDefault("cardNumber", "1234"));
                    break;
            }
            if (ok) {
                cart.clearCart();
                List<Order> orders = paymentService.getOrdersByUsername(username);
                sendJson(exchange, 200, "{\"success\":true,\"orderId\":" +
                        toJson(orders.get(orders.size() - 1).getOrderId()) + "}");
            } else {
                sendJson(exchange, 200, "{\"success\":false}");
            }
        }
    }

    static class OrdersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String username = null;
            if (query != null) {
                for (String p : query.split("&")) {
                    if (p.startsWith("user=")) username = p.substring(5);
                }
            }
            List<Order> orders = paymentService.getOrdersByUsername(username);
            List<Map<String, Object>> result = new ArrayList<>();
            for (Order o : orders) {
                Map<String, Object> map = new HashMap<>();
                map.put("orderId", o.getOrderId());
                map.put("total", o.getTotalAmount());
                map.put("paymentMethod", o.getPaymentMethod());
                map.put("status", o.getStatus());
                map.put("time", o.getOrderTime().toString());
                result.add(map);
            }
            sendJson(exchange, 200, toJson(result));
        }
    }

    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            authService.logout();
            sendJson(exchange, 200, "{\"success\":true}");
        }
    }
}
