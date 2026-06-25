package com.ecommerce.dto;

/**
 * 统一接口返回格式
 * {"code":0, "msg":"success", "data":[...]}
 */
public class Result {
    private int code;
    private String msg;
    private Object data;

    public static Result ok(Object data) {
        Result r = new Result();
        r.code = 0;
        r.msg = "success";
        r.data = data;
        return r;
    }

    public static Result fail(String msg) {
        Result r = new Result();
        r.code = 1;
        r.msg = msg;
        r.data = null;
        return r;
    }

    // ====== getter / setter ======
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}
