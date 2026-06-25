package com.ecommerce.controller;

import com.ecommerce.dto.Result;
import com.ecommerce.service.ChartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 数据接口
 * 所有接口返回统一格式: {"code":0, "msg":"success", "data":[...]}
 *
 * 分页参数为可选：不传则返回全量数据（大屏场景），传了则走分页查询
 */
@RestController
@RequestMapping("/api")
@CrossOrigin  // 允许前端跨域访问
public class ChartController {

    @Autowired
    private ChartService chartService;

    // ==================== 分析接口 ====================

    /**
     * PV/UV 流量统计
     * @param page 可选，页码（从1开始），不传返回全量
     * @param size 可选，每页条数，默认20
     */
    @GetMapping("/chart/pvuv")
    public Result getPvUv(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        if (page != null && page > 0) {
            return Result.ok(chartService.getPvUvPage(page, size));
        }
        return Result.ok(chartService.getPvUv());
    }

    /** 热销商品 Top10 */
    @GetMapping("/chart/hot")
    public Result getHotTop10() {
        return Result.ok(chartService.getHotTop10());
    }

    /**
     * 用户画像标签
     * @param page 可选，页码（从1开始），不传返回全量
     * @param size 可选，每页条数，默认20
     */
    @GetMapping("/chart/userTags")
    public Result getUserTags(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        if (page != null && page > 0) {
            return Result.ok(chartService.getUserTagsPage(page, size));
        }
        return Result.ok(chartService.getUserTags());
    }

    // ==================== 健康检查 ====================
    @GetMapping("/ping")
    public String ping() {
        return "OK";
    }
}
