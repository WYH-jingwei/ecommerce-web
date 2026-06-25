package com.ecommerce.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

/**
 * 业务数据 Mapper — 订单 / 商品绩效
 */
public interface BusinessMapper {

    // ==================== 订单 ====================
    @Select("SELECT COUNT(*) FROM orders")
    int countOrders();

    @Select("SELECT * FROM orders ORDER BY create_time DESC LIMIT #{size} OFFSET #{offset}")
    List<Map<String, Object>> getOrdersPage(@Param("offset") int offset, @Param("size") int size);

    @Select("SELECT * FROM orders ORDER BY create_time DESC")
    List<Map<String, Object>> getOrdersAll();

    /** 按状态统计 */
    @Select("SELECT status AS name, COUNT(*) AS value FROM orders GROUP BY status")
    List<Map<String, Object>> getOrderStatusStats();

    /** 每日订单金额趋势 */
    @Select("SELECT SUBSTRING(create_time,1,10) AS date, COUNT(*) AS cnt, SUM(amount) AS amount FROM orders GROUP BY SUBSTRING(create_time,1,10) ORDER BY date")
    List<Map<String, Object>> getOrderDaily();

    // ==================== 商品绩效 ====================
    @Select("SELECT * FROM product_stats ORDER BY sales_count DESC")
    List<Map<String, Object>> getProductStats();

    @Select("SELECT category AS name, SUM(sales_amount) AS value FROM product_stats GROUP BY category ORDER BY value DESC")
    List<Map<String, Object>> getCategorySales();
}
