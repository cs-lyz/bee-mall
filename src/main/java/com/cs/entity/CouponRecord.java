package com.cs.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("tb_newbee_mall_user_coupon_record")
@Builder
public class CouponRecord {

    private Long couponUserId;

    private Long userId;

    private Long couponId;

    private Integer useStatus;

    private LocalDateTime usedTime;

    private Long orderId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Byte isDeleted;
}
