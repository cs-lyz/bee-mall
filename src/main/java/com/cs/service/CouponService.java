package com.cs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.Coupon;
import com.cs.entity.CouponRecord;
import com.cs.mapper.CouponMapper;
import com.cs.mapper.CouponRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CouponService extends ServiceImpl<CouponMapper, Coupon> {
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private CouponRecordMapper couponRecordMapper;
    public Result<List<Coupon>>  checkCouponAvail(Long userId) {
        //1.先查可以领取的优惠券（不看领取记录）
        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Coupon::getIsDeleted,0)//没被删除的
                .eq(Coupon::getCouponType,0)//优惠券赠送类型，0用户可领  1注册送   2优惠券码兑换；
                .le(Coupon::getCouponStartTime, LocalDateTime.now())
                .ge(Coupon::getCouponEndTime, LocalDateTime.now())
        ;
        List<Coupon> coupons_r = couponMapper.selectList(queryWrapper);
        if(coupons_r.isEmpty()){
            return Result.fail(HttpStatusEnum.PERMISSION_DENIED.getCode(), "没有可领的优惠券");
        }

//        2.查看用户限制和券的剩余数量
        List<Coupon> coupons = new ArrayList<>();  //最终要返回的结果


        for (Coupon coupon : coupons_r) {
            //券的剩余数量
            LambdaQueryWrapper<CouponRecord> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(CouponRecord::getCouponId,coupon.getCouponId());
            List<CouponRecord> couponRecords_r=couponRecordMapper.selectList(queryWrapper1);
            if(coupon.getCouponTotal()!=0){//不是无限张的
                if(couponRecords_r.size()>=coupon.getCouponTotal()){//券没了
                    continue;
                }
            }
            //然后看这张券的用户限制
            if(coupon.getCouponLimit()==1){//  限制领一张  看couponRecords_r里面有没有userId领过的券
                boolean flag=false;
                for(CouponRecord couponRecord:couponRecords_r){
                    if(couponRecord.getCouponUserId().equals(userId)){
                        flag=true;
                        break;
                    }
                }
                //找到领取记录为真
                if(flag){
                    continue;
                }
            }
            coupons.add(coupon);
        }
        return Result.success("查询成功",coupons);
    }
}
//List<Long> couponIds = coupons_r.stream()
//            .map(Coupon::getCouponId)
//            .collect(Collectors.toList());
//这段代码的作用是将一个 Coupon 对象列表（coupons_r）中的每个 Coupon
// 对象的 couponId 属性提取出来，组成一个新的 List<Long> 列表。