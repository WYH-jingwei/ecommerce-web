package com.ecommerce.mapper;

import com.ecommerce.entity.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 数据查询 Mapper
 * 同时提供全量查询（大屏用）和分页查询（列表用）
 */
public interface ChartMapper {

    // ==================== PV/UV ====================

    /** 全量查询 — 大屏默认 */
    @Select("SELECT stat_date, category_id, pv, uv FROM pv_uv_stats")
    List<PvUv> getPvUv();

    /** 总数 */
    @Select("SELECT COUNT(*) FROM pv_uv_stats")
    int countPvUv();

    /** 分页查询 */
    @Select("SELECT stat_date, category_id, pv, uv FROM pv_uv_stats LIMIT #{size} OFFSET #{offset}")
    List<PvUv> getPvUvPage(@Param("offset") int offset, @Param("size") int size);

    // ==================== 热销 Top10 ====================

    /** Top10 数据量固定，不需要分页 */
    @Select("SELECT stat_date, product_id, product_name, buy_count, rank_no FROM hot_top10 ORDER BY rank_no")
    List<HotProduct> getHotTop10();

    // ==================== 用户标签 ====================

    /** 全量查询 */
    @Select("SELECT user_id, username, gender, age, city, total_buy, total_amount, pref_category FROM user_tags")
    List<UserTag> getUserTags();

    /** 总数 */
    @Select("SELECT COUNT(*) FROM user_tags")
    int countUserTags();

    /** 分页查询 */
    @Select("SELECT user_id, username, gender, age, city, total_buy, total_amount, pref_category FROM user_tags LIMIT #{size} OFFSET #{offset}")
    List<UserTag> getUserTagsPage(@Param("offset") int offset, @Param("size") int size);
}
