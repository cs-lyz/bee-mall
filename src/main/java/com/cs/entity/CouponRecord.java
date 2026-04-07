package com.cs.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_newbee_mall_user_coupon_record")
public class CouponRecord {

    private Long couponUserId;

    private Long userId;

    private Long couponId;

    private Byte useStatus;

    private LocalDateTime usedTime;

    private Long orderId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Byte isDeleted;
}
