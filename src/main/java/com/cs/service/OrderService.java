package com.cs.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.*;
import com.cs.mapper.*;
import com.cs.tool.OrderNoUtil;
import com.cs.vo.OrderItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private CouponRecordMapper couponRecordMapper;
    @Autowired
    private CouponService couponService;

    public Result<String> createSeckillOrder(HttpSession session, Order order) {

    }
    public Result<String> createOrder(Long userId, List<OrderItemVO> orderItemsVO) {
        //查看商品数量是否够  跟优惠券是否可以用于该商品  商品是否下架
        int total_price = 0;
        Map<Integer,Goods> goodsIdToGoods = new HashMap<>();
        for (OrderItemVO orderItemVO : orderItemsVO) {
            Goods goods =goodsMapper.selectById(orderItemVO.getGoodsId());
            goodsIdToGoods.put(orderItemVO.getGoodsId(),goods);
            if(goods==null||goods.getGoodsSellStatus()==0 ||goods.getStockNum()<orderItemVO.getNums()){
                return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"该商品无效,请重新下单："+orderItemVO.getGoodsId());
            }
            //优惠券是否可用于该商品   是不是要先检查优惠券记录，跟优惠券是否过期
            LambdaQueryWrapper<CouponRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CouponRecord::getUserId,userId).eq(CouponRecord::getIsDeleted,false)
                    .eq(CouponRecord::getUseStatus,0);
            CouponRecord couponRecord = couponRecordMapper.selectOne(queryWrapper);
            Coupon coupon = couponMapper.selectById(orderItemVO.getCouponId());
            //okok 现在优惠券记录是好的
            if(couponRecord==null){
                return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"没有该优惠券领取记录："+orderItemVO.getCouponId());
            }
            if(coupon==null){
                return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"该优惠券不存在或已被下架："+orderItemVO.getCouponId());
            }
            if(coupon.getIsDeleted()||coupon.getCouponStartTime().isAfter(LocalDateTime.now())||coupon.getCouponEndTime().isBefore(LocalDateTime.now()) ){
                couponRecord.setUseStatus(3);
                couponRecord.setUpdateTime(LocalDateTime.now());
                couponRecordMapper.updateById(couponRecord);
                return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"该优惠券不存在或已被下架："+orderItemVO.getCouponId());
            }

            //现在要判断优惠券能不能用到这个商品上
            if(!couponService.checkCouponUsefulForGood(orderItemVO.getCouponId(),orderItemVO.getGoodsId())){
                return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"优惠券:"+orderItemVO.getCouponId()+"  不可用于该商品"+orderItemVO.getGoodsId());
            }
            total_price+=orderItemVO.getNums()*(goods.getOriginalPrice()-coupon.getDiscount());
        }
        String orderNo=OrderNoUtil.generateOrderNo();
        while(orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo,orderNo))>0){
            orderNo=OrderNoUtil.generateOrderNo();
        }
        Order order =Order.builder().orderNo(orderNo).userId(userId)
                .totalPrice(total_price).build();
        // 插入成功后，主键已经自动赋值给了 order 对象
        orderMapper.insert(order);
        //神啊，终于结束了  okok现在创建订单   减少库存
        for(OrderItemVO orderItemVO:orderItemsVO) {
            goodsMapper.update(new LambdaUpdateWrapper<Goods>()
                    .setSql("stock_num = stock_num - " + orderItemVO.getNums())  // 字段名需和表一致
                    .eq(Goods::getGoodsId, orderItemVO.getGoodsId())
                    .gt(Goods::getStockNum, orderItemVO.getNums()));
            Goods temp = goodsIdToGoods.get(orderItemVO.getGoodsId());
            OrderItem orderItem = OrderItem.builder().orderId(order.getOrderId())
                    .goodsId(orderItemVO.getGoodsId()).goodsName(temp.getGoodsName())
                    .goodsCoverImg(temp.getGoodsCoverImg()).sellingPrice(temp.getOriginalPrice())
                    .goodsCount(orderItemVO.getNums()).build();
            orderItemMapper.insert(orderItem);
        }
        return Result.success("订单创建成功",orderNo);
    }

    public Result<String> payOrder(int payType, Long userId, String orderNo) {

        //1.检查orderNo跟userId是否能对得上  然后订单状态是否是未支付
        Order order=orderMapper.selectOne(new LambdaQueryWrapper<Order>().eq(Order::getOrderNo,orderNo));
        if(order==null || order.getIsDeleted()==0 || !order.getUserId().equals(userId)){
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), "订单异常");
        }
        if(order.getOrderStatus()==0 ) {
            if(order.getPayStatus()==1){
                return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), "订单异常");
            }else{//ok了，可以支付了
                //TODO  支付模块先放着吧
                return null;
            }
        }else if(order.getOrderStatus()>=1) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"订单已支付");
        }else {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), "订单异常");
        }
    }
}
