package com.cs.exception;

public class SeckillException extends RuntimeException {
    private final int code;

    // 常用：仅传错误码和消息
    public SeckillException(int code, String message) {
        super(message);
        this.code = code;
    }

    // 快捷静态方法：重复抢购
    public static SeckillException repeated() {
        return new SeckillException(-1, "您已经参与过该活动");
    }

    // 快捷静态方法：库存不足
    public static SeckillException soldOut() {
        return new SeckillException(-2, "商品已售罄");
    }

    public int getCode() {
        return code;
    }
}