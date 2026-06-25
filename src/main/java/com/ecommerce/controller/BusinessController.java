package com.ecommerce.controller;

import com.ecommerce.dto.Result;
import com.ecommerce.mapper.BusinessMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 业务数据接口 — 订单 / 商品
 */
@RestController
@RequestMapping("/api")
public class BusinessController {

    @Autowired
    private BusinessMapper businessMapper;

    // ==================== 订单 ====================

    /** 订单列表（分页） */
    @GetMapping("/orders")
    public Result getOrders(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false, defaultValue = "15") Integer size) {
        if (page != null && page > 0) {
            int offset = (page - 1) * size;
            List<Map<String, Object>> list = businessMapper.getOrdersPage(offset, size);
            int total = businessMapper.countOrders();
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("list", list);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (int) Math.ceil((double) total / size));
            return Result.ok(result);
        }
        return Result.ok(businessMapper.getOrdersAll());
    }

    /** 订单状态分布（饼图） */
    @GetMapping("/orders/status")
    public Result getOrderStatus() {
        return Result.ok(businessMapper.getOrderStatusStats());
    }

    /** 每日订单趋势 */
    @GetMapping("/orders/daily")
    public Result getOrderDaily() {
        return Result.ok(businessMapper.getOrderDaily());
    }

    // ==================== 商品 ====================

    /** 商品绩效列表 */
    @GetMapping("/products")
    public Result getProducts() {
        return Result.ok(businessMapper.getProductStats());
    }

    /** 品类销售额 */
    @GetMapping("/products/category")
    public Result getCategorySales() {
        return Result.ok(businessMapper.getCategorySales());
    }
}
