package com.brewgo.util;

import com.brewgo.model.Category;
import com.brewgo.model.Order;
import com.brewgo.model.OrderItem;
import com.brewgo.model.Product;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Provides demo/mock data so the app can be fully tested without a backend or Firebase.
 * Set DEMO_MODE = false before connecting to a real backend.
 */
public class MockDataProvider {

    public static final boolean DEMO_MODE = false;

    // ──────────────────────────────────────────────
    // Categories
    // ──────────────────────────────────────────────
    public static List<Category> getCategories() {
        List<Category> list = new ArrayList<>();
        list.add(makeCategory(0, "All",       "All items",          true));
        list.add(makeCategory(1, "Hot Coffee","Freshly brewed hot coffee", true));
        list.add(makeCategory(2, "Cold Brew", "Chilled cold brews", true));
        list.add(makeCategory(3, "Snacks",    "Light bites",        true));
        list.add(makeCategory(4, "Specialty", "Signature drinks",   true));
        return list;
    }

    private static Category makeCategory(int id, String name, String desc, boolean active) {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        c.setDescription(desc);
        c.setActive(active);
        return c;
    }

    // ──────────────────────────────────────────────
    // Products
    // ──────────────────────────────────────────────
    private static final List<Product> ALL_PRODUCTS = new ArrayList<>(Arrays.asList(
        makeProduct(1, 1, "Espresso",      "Rich single-shot espresso",         280,  "https://picsum.photos/seed/espresso/300/300"),
        makeProduct(2, 1, "Cappuccino",    "Espresso with steamed milk foam",   320,  "https://picsum.photos/seed/cappuccino/300/300"),
        makeProduct(3, 1, "Latte",         "Smooth espresso with steamed milk", 350,  "https://picsum.photos/seed/latte/300/300"),
        makeProduct(4, 1, "Americano",     "Espresso with hot water",           300,  "https://picsum.photos/seed/americano/300/300"),
        makeProduct(5, 2, "Cold Brew",     "12-hour slow brewed cold coffee",   380,  "https://picsum.photos/seed/coldbrew/300/300"),
        makeProduct(6, 2, "Iced Latte",    "Latte served over ice",             380,  "https://picsum.photos/seed/icedlatte/300/300"),
        makeProduct(7, 3, "Croissant",     "Buttery flaky croissant",           250,  "https://picsum.photos/seed/croissant/300/300"),
        makeProduct(8, 3, "Cheesecake",    "Classic New York cheesecake slice", 450,  "https://picsum.photos/seed/cheesecake/300/300"),
        makeProduct(9, 4, "Matcha Latte",  "Premium Japanese matcha with milk", 420,  "https://picsum.photos/seed/matcha/300/300"),
        makeProduct(10, 4, "Mocha",        "Espresso with chocolate and milk",  390,  "https://picsum.photos/seed/mocha/300/300")
    ));

    public static List<Product> getProducts(Integer categoryId) {
        if (categoryId == null || categoryId == 0) {
            return new ArrayList<>(ALL_PRODUCTS);
        }
        List<Product> filtered = new ArrayList<>();
        for (Product p : ALL_PRODUCTS) {
            if (p.getCategoryId() == categoryId) filtered.add(p);
        }
        return filtered;
    }

    private static Product makeProduct(int id, int catId, String name, String desc, double price, String imgUrl) {
        Product p = new Product();
        p.setId(id);
        p.setCategoryId(catId);
        p.setName(name);
        p.setDescription(desc);
        p.setPrice(price);
        p.setImageUrl(imgUrl);
        p.setAvailable(true);
        p.setStockQty(99);
        return p;
    }

    // ──────────────────────────────────────────────
    // Demo Orders
    // ──────────────────────────────────────────────
    public static List<Order> getDemoOrders() {
        List<Order> orders = new ArrayList<>();

        Order o1 = new Order();
        o1.setId(1001);
        o1.setUserId("demo_001");
        o1.setTotalAmount(700);
        o1.setPaymentMethod("COD");
        o1.setPaymentStatus("PENDING");
        o1.setOrderStatus("DELIVERED");
        o1.setDeliveryType("DELIVERY");
        o1.setDeliveryAddress("42/A, Galle Road, Colombo 03");
        o1.setCreatedAt("2025-07-15 10:30:00");
        o1.setItems(Arrays.asList(makeOrderItem(1, "Espresso", 280, 1), makeOrderItem(3, "Latte", 350, 1)));

        Order o2 = new Order();
        o2.setId(1002);
        o2.setUserId("demo_001");
        o2.setTotalAmount(380);
        o2.setPaymentMethod("CARD");
        o2.setPaymentStatus("PAID");
        o2.setOrderStatus("PREPARING");
        o2.setDeliveryType("PICKUP");
        o2.setDeliveryAddress("");
        o2.setCreatedAt("2025-07-16 14:15:00");
        o2.setItems(Arrays.asList(makeOrderItem(5, "Cold Brew", 380, 1)));

        orders.add(o1);
        orders.add(o2);
        return orders;
    }

    private static OrderItem makeOrderItem(int productId, String name, double price, int qty) {
        OrderItem item = new OrderItem();
        item.setProductId(productId);
        item.setProductName(name);
        item.setUnitPrice(price);
        item.setQuantity(qty);
        item.setSubtotal(price * qty);
        return item;
    }
}
