package com.cs.service;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.entity.Coupon;
import com.cs.entity.CouponRecord;
import com.cs.mapper.CouponMapper;
import com.cs.mapper.CouponRecordMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public class CouponRecordService extends ServiceImpl<CouponRecordMapper, CouponRecord> {
}
