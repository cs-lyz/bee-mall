package com.cs.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
@Data
@TableName("tb_newbee_mall_seckill_success")
@Builder
public class SeckillSuccess {
    
    private Long secId;

    private Long seckillId;

    private Long userId;

    private Byte state;

    private LocalDateTime createTime;
}
