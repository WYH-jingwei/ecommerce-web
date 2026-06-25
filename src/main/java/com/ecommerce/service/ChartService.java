package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.mapper.ChartMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图表数据业务层
 * 封装分页逻辑，Controller 只做路由
 */
@Service
public class ChartService {

    @Autowired
    private ChartMapper chartMapper;

    // ==================== PV/UV ====================

    /** 全量查询（大屏默认） */
    public List<PvUv> getPvUv() {
        return chartMapper.getPvUv();
    }

    /** 分页查询 */
    public Map<String, Object> getPvUvPage(int page, int size) {
        int offset = (page - 1) * size;
        List<PvUv> list = chartMapper.getPvUvPage(offset, size);
        int total = chartMapper.countPvUv();
        return buildPageMap(list, total, page, size);
    }

    // ==================== 热销 Top10 ====================

    /** Top10 数据量固定，不需要分页 */
    public List<HotProduct> getHotTop10() {
        return chartMapper.getHotTop10();
    }

    // ==================== 用户标签 ====================

    /** 全量查询 */
    public List<UserTag> getUserTags() {
        return chartMapper.getUserTags();
    }

    /** 分页查询 */
    public Map<String, Object> getUserTagsPage(int page, int size) {
        int offset = (page - 1) * size;
        List<UserTag> list = chartMapper.getUserTagsPage(offset, size);
        int total = chartMapper.countUserTags();
        return buildPageMap(list, total, page, size);
    }

    // ==================== 分页结果封装 ====================
    private Map<String, Object> buildPageMap(List<?> list, int total, int page, int size) {
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        return result;
    }
}
