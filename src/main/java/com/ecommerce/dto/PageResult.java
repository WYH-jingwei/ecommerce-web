package com.ecommerce.dto;

import java.util.List;

/**
 * 分页结果封装（可选，给需要分页信息的场景使用）
 * {"code":0, "msg":"success", "data":{ "list":[...], "total":100, "page":1, "size":20, "totalPages":5 }}
 */
public class PageResult {
    private List<?> list;
    private long total;
    private int page;
    private int size;
    private int totalPages;

    public static PageResult of(List<?> list, long total, int page, int size) {
        PageResult pr = new PageResult();
        pr.list = list;
        pr.total = total;
        pr.page = page;
        pr.size = size;
        pr.totalPages = (int) Math.ceil((double) total / size);
        return pr;
    }

    // ====== getter / setter ======
    public List<?> getList() { return list; }
    public void setList(List<?> list) { this.list = list; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}
