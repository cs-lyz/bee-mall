package com.cs.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.entity.Order;
import com.cs.mapper.OrderMapper;
import org.springframework.stereotype.Service;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {
}
