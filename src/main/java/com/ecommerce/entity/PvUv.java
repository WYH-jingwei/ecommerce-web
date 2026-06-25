package com.ecommerce.entity;

/**
 * PV/UV 统计
 */
public class PvUv {
    private String statDate;
    private String categoryId;
    private int pv;
    private int uv;

    public String getStatDate() { return statDate; }
    public void setStatDate(String statDate) { this.statDate = statDate; }
    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }
    public int getPv() { return pv; }
    public void setPv(int pv) { this.pv = pv; }
    public int getUv() { return uv; }
    public void setUv(int uv) { this.uv = uv; }
}
