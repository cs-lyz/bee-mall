package com.cs.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SeckillVO {
    private Long seckillId;

    private Long goodsId;

    private Integer seckillPrice;//降到多少钱

    private LocalDateTime seckillBegin;

    private LocalDateTime seckillEnd;
}
