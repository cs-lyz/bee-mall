package com.cs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
@Data
@TableName("tb_newbee_mall_coupon")
public class Coupon {
    private Integer couponId;

    private String couponName;

    private String couponDesc;

    private Integer couponTotal;

    private Integer discount;

    private Integer min;

    private Byte couponLimit;

    private Byte couponType;

    private Byte goodsType;

    private String goodsValue;

    private String couponCode;

    private LocalDateTime couponStartTime;

    private LocalDateTime couponEndTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;
}
