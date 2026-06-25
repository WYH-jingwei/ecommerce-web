package com.ecommerce.entity;

/**
 * 用户标签/画像
 */
public class UserTag {
    private String userId;
    private String username;
    private String gender;
    private int age;
    private String city;
    private int totalBuy;
    private double totalAmount;
    private String prefCategory;

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public int getTotalBuy() { return totalBuy; }
    public void setTotalBuy(int totalBuy) { this.totalBuy = totalBuy; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getPrefCategory() { return prefCategory; }
    public void setPrefCategory(String prefCategory) { this.prefCategory = prefCategory; }
}
