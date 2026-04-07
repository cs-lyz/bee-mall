package com.cs.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.entity.Goods;
import com.cs.mapper.GoodsMapper;
import org.springframework.stereotype.Service;

@Service
public class GoodsService extends ServiceImpl<GoodsMapper,Goods> {
}
