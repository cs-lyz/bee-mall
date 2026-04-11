package com.cs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.Coupon;
import com.cs.entity.CouponRecord;
import com.cs.entity.Goods;
import com.cs.mapper.CouponMapper;
import com.cs.mapper.CouponRecordMapper;
import com.cs.mapper.GoodsCategoryMapper;
import com.cs.mapper.GoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CouponService extends ServiceImpl<CouponMapper, Coupon> {
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private CouponRecordMapper couponRecordMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private GoodsCategoryMapper goodsCategoryMapper;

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

    public Result<String> getCoupon(Long userId, Integer couponId) {
        //首先看看用户能不能领这个coupon

        //先查看coupon数量

        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Coupon::getCouponId,couponId)
                .eq(Coupon::getIsDeleted,0)//没被删除的
                .eq(Coupon::getCouponType,0)//优惠券赠送类型，0用户可领  1注册送   2优惠券码兑换；
                .le(Coupon::getCouponStartTime, LocalDateTime.now())
                .ge(Coupon::getCouponEndTime, LocalDateTime.now())
        ;
        Coupon coupon=couponMapper.selectOne(queryWrapper);
        if(coupon==null){
            return Result.fail(HttpStatusEnum.BUSINESS_ERROR.getCode(), "优惠券不存在或者优惠券已过期");
        }

        if(coupon.getCouponTotal()!=0){  //不是无限量的
            LambdaQueryWrapper<CouponRecord> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(CouponRecord::getCouponId,coupon.getCouponId()).eq(CouponRecord::getIsDeleted,false);
            Long couponNum=couponRecordMapper.selectCount(queryWrapper1);
            if(couponNum>=coupon.getCouponTotal()){
                return Result.fail(HttpStatusEnum.BUSINESS_ERROR.getCode(), "优惠券已被领完");
            }
        }
        if(coupon.getCouponLimit()==1){//用户限制领一张
            LambdaQueryWrapper<CouponRecord> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(CouponRecord::getCouponId,coupon.getCouponId())
                    .eq(CouponRecord::getUserId,userId)
                    .eq(CouponRecord::getIsDeleted,false);
            Long couponNum=couponRecordMapper.selectCount(queryWrapper1);
            if(couponNum!=0){
                return Result.fail(HttpStatusEnum.BUSINESS_ERROR.getCode(), "优惠券已经领过了");
            }
        }

        //ok呀  反正现在要领优惠券了  插入领取记录  然后呢  coupon这个表什么都不要动
        CouponRecord couponRecord=CouponRecord.builder().couponId(coupon.getCouponId())
                .couponUserId(userId).createTime(LocalDateTime.now()).updateTime(LocalDateTime.now()).build();
        couponRecordMapper.insert(couponRecord);
        return Result.success("领取成功",null);
    }
//TODO  用之前要先去数据库里查一下是否过期
    public Result<String> useCoupon(Long userId, Integer couponId) {
        //ok呀 只用改一个record就行
        LambdaQueryWrapper<CouponRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CouponRecord::getCouponId,couponId)
                .eq(CouponRecord::getIsDeleted,false)
                .eq(CouponRecord::getUserId,userId)
                .eq(CouponRecord::getUseStatus,0);
        ;
        Long couponNum=couponRecordMapper.selectCount(queryWrapper);
        if(couponNum!=1){
            return Result.fail(HttpStatusEnum.BUSINESS_ERROR.getCode(), "优惠券已经用过或过期");
        }
        LambdaUpdateWrapper<CouponRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(CouponRecord::getCouponId,couponId)
                .eq(CouponRecord::getUserId,userId).set(CouponRecord::getUseStatus,1);
        couponRecordMapper.update(updateWrapper);
        return null;
    }
//TODO 把用户可以领取的 用于该商品的 优惠券也显示出来

//    最初级的，先把用户已有的券 可以用到这个商品上的 显示出来
    public Result<List<Coupon>> checkCouponsUseful(Long userId, Integer goodsId) {
        Goods goods= goodsMapper.selectById(goodsId);
        if(goods==null || goods.getGoodsSellStatus()==0){
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), "该商品不存在或已过期");
        }
        //先把用户有的券查出来
        LambdaQueryWrapper<CouponRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CouponRecord::getUserId,userId).eq(CouponRecord::getIsDeleted,false)
                .eq(CouponRecord::getUseStatus,0);
        List<CouponRecord> couponRecords=couponRecordMapper.selectList(queryWrapper);
        if(couponRecords.isEmpty()){
            return Result.success("没有可用优惠券",null);
        }
        List<Coupon> coupons=new ArrayList<>();
        //然后
        for(CouponRecord couponRecord:couponRecords){
            //查表 coupon 先看优惠券对应的 goods_type
            LambdaQueryWrapper<Coupon> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(Coupon::getCouponId,couponRecord.getCouponId())
                    .eq(Coupon::getIsDeleted,0)//没被删除的
                    .le(Coupon::getCouponStartTime, LocalDateTime.now())
                    .ge(Coupon::getCouponEndTime, LocalDateTime.now())
                    .select(Coupon::getGoodsType, Coupon::getGoodsValue);  // 一次性选择两个字段
            ;
            Coupon temp=couponMapper.selectOne(queryWrapper1);
            if(checkCouponUsefulForGood(temp.getCouponId(),goodsId)){
                coupons.add(temp);
            }
        }
        return Result.success("查询成功，可用优惠券如下",coupons);
    }


//传入时先检查couponId和goodsId有效   这里仅检查是否为空
    public boolean checkCouponUsefulForGood(Integer couponId,Integer goodsId){
        Coupon temp=couponMapper.selectById(couponId);
        Goods goods= goodsMapper.selectById(goodsId);
        if(temp==null ||goods==null){
            return false;
        }
        if(temp.getGoodsType()==0){  //=0 全部商品可用
            return true;
        }else if(temp.getGoodsType()==1){//有类别限制
            String goodsValue= temp.getGoodsValue();
            String[] goodsValueList= goodsValue.split(",");
            List<Long> goodsValueIntList = new ArrayList<>();  //可能是第一类 第二类 或者第三类
            for (String s : goodsValueList) {
                goodsValueIntList.add(Long.parseLong(s.trim()));
            }
            //ok呀，对应类别也有了，就是还不知道商品属于哪一类
            // 首先 goodsId肯定是第三类的  查看它的父Id 跟父父ID有没有在这个集合里面，有就是能用，没有就是不管
            Long categoryId= goods.getGoodsCategoryId();
            if(goodsValueIntList.contains(categoryId)){
                return true;
            }else{
                Long parentId= goodsCategoryMapper.selectById(categoryId).getParentId();
                if(goodsValueIntList.contains(parentId)){//父ID也没有
                    return true;
                }else{
                    Long p_parentId= goodsCategoryMapper.selectById(parentId).getParentId();
                    if(goodsValueIntList.contains(p_parentId)){
                        return true;
                    }
                }
            }
            return  false;
        }else {//商品限制
            String goodsValue= temp.getGoodsValue();
            String[] goodsValueList= goodsValue.split(",");
            List<Integer> goodsValueIntList = new ArrayList<>();
            for (String s : goodsValueList) {
                goodsValueIntList.add(Integer.parseInt(s.trim()));
            }
            return goodsValueIntList.contains(goodsId);
        }

    }

}



//List<Long> couponIds = coupons_r.stream()
//            .map(Coupon::getCouponId)
//            .collect(Collectors.toList());
//这段代码的作用是将一个 Coupon 对象列表（coupons_r）中的每个 Coupon
// 对象的 couponId 属性提取出来，组成一个新的 List<Long> 列表。