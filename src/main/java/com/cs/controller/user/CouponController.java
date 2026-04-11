package com.cs.controller.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cs.common.Result;
import com.cs.entity.Coupon;
import com.cs.entity.CouponRecord;
import com.cs.mapper.CouponRecordMapper;
import com.cs.service.CouponRecordService;
import com.cs.service.CouponService;
import com.cs.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/user/coupon")
public class CouponController {

    @Autowired
    private CouponRecordService couponRecordService;
    @Autowired
    private CouponService couponService;
    @Autowired
    private GoodsService goodsService;
    //查询用户已有的优惠券
    public Result<List<CouponRecord>> checkCouponHave(HttpSession session){
        Long userId = (Long)session.getAttribute("userId");
        LambdaQueryWrapper<CouponRecord> wrapper=new LambdaQueryWrapper<>();
        wrapper.eq(CouponRecord::getUserId,userId).eq(CouponRecord::getIsDeleted,0);
        return  Result.success("查询成功",couponRecordService.list(wrapper)) ;
    }

//查询用户可领取的优惠券
    public Result<List<Coupon>> checkCoupon(HttpSession session){
        Long userId = (Long)session.getAttribute("userId");
        return couponService.checkCouponAvail(userId);
    }
//    用户领取优惠券
    public Result<String> getCoupon(HttpSession session,Integer couponId){
        Long userId = (Long)session.getAttribute("userId");
        return couponService.getCoupon(userId,couponId);
    }

//    查询商品可用优惠券  用户已有的券
    public Result<List<Coupon>> checkCouponsUseful(HttpSession session,Integer goodsId){
        Long userId = (Long)session.getAttribute("userId");
        return couponService.checkCouponsUseful(userId,goodsId);
    }
}
