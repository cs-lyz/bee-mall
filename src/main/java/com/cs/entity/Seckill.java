package com.cs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
@Data
@TableName("tb_newbee_mall_seckill")

public class Seckill {
    private Long seckillId;

    private Long goodsId;

    private Integer seckillPrice;

    private Integer seckillNum;

    private Boolean seckillStatus;

    private LocalDateTime seckillBegin;

    private LocalDateTime seckillEnd;

    private Integer seckillRank;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;
}
