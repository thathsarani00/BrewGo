package com.brewgo.network;

import com.brewgo.model.Category;
import com.brewgo.model.Order;
import com.brewgo.model.Product;
import com.brewgo.model.TrackingLocation;
import com.brewgo.model.User;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // auth
    @POST("api/auth/register")
    Call<Void> register(@Body User user);

    @POST("api/auth/login")
    Call<User> login(@Body User user);

    // categories
    @GET("api/categories")
    Call<List<Category>> getCategories();

    // products
    @GET("api/products")
    Call<List<Product>> getProducts(@Query("categoryId") Integer categoryId);

    @GET("api/products/{id}")
    Call<Product> getProduct(@Path("id") int productId);

    // orders
    @POST("api/orders")
    Call<Order> placeOrder(@Body Order order);

    @GET("api/orders/{id}")
    Call<Order> getOrder(@Path("id") int orderId);

    @GET("api/orders/user/{userId}")
    Call<List<Order>> getUserOrders(@Path("userId") String userId);

    @PUT("api/orders/{id}")
    Call<Order> updateOrder(@Path("id") int orderId, @Body Map<String, String> body);

    // payhere
    @POST("api/payhere/hash")
    Call<Map<String, String>> getPayHereHash(@Body Map<String, Object> body);

    // payments – update status after PayHere success
    @PUT("api/payments/{orderId}")
    Call<Map<String, Object>> updatePaymentStatus(@Path("orderId") int orderId, @Body Map<String, String> body);

    // delivery tracking
    @GET("api/delivery/{orderId}")
    Call<TrackingLocation> getRiderLocation(@Path("orderId") int orderId);

    @PUT("api/delivery/{orderId}")
    Call<Void> updateRiderLocation(@Path("orderId") int orderId, @Body TrackingLocation location);
}
