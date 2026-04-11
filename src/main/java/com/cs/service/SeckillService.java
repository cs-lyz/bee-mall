package com.cs.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.common.Constant;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.*;
import com.cs.exception.SeckillException;
import com.cs.mapper.*;
import com.cs.tool.OrderNoUtil;
import com.cs.vo.SeckillVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class SeckillService extends ServiceImpl<SeckillMapper, Seckill> {
    @Autowired
    private RedisScript<Long> seckillScript;
//专为 String <-> String 设计，是 Lua 脚本操作的标配。
    @Autowired
    private StringRedisTemplate stringRedisTemplate; // 使用String序列化器避免乱码
    @Autowired
    private SeckillSuccessMapper seckillSuccessMapper;
    @Autowired
    RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;


    public Result<String> execute(Long userId, Long seckillId) {
        //1.先在Redis里原子的减少库存  如果是0报错 然后把用户记录写到Redis里面
        Long i=doSeckill(seckillId.toString(),userId.toString());
        if(i==-1){
            return Result.fail(HttpStatusEnum.PERMISSION_DENIED.getCode(), "重复抢购");
        } else if (i == -2) {
            return Result.fail(HttpStatusEnum.PERMISSION_DENIED.getCode(), "库存不足");
        }else{//返回1 成功了  然后就创建秒杀订单？  yes,然后插入用户记录
            String orderNo= transactionTemplate.execute(state-> {
                SeckillSuccess seckillSuccess= SeckillSuccess.builder().seckillId(seckillId)
                        .userId(userId).state((byte) 0).build();
                seckillSuccessMapper.insert(seckillSuccess);
                //在Redis里面查VO
                SeckillVO seckillVO= (SeckillVO) redisTemplate.opsForValue().get(String.format(Constant.SECKILL_VO_KEY,seckillId));
                if(seckillVO==null){
                    throw new SeckillException(HttpStatusEnum.BUSINESS_ERROR.getCode(), "系统错误");
                }
                Goods goods=goodsMapper.selectById(seckillVO.getGoodsId());
                //插入订单order,orderItem
                String orderNo1=OrderNoUtil.generateOrderNo();
    //            TODO 用户名和电话，地址
                Order order= Order.builder().orderNo(orderNo1).userId(userId)
                        .totalPrice(seckillVO.getSeckillPrice()).build();
                orderMapper.insert(order);
                OrderItem orderItem= OrderItem.builder().orderId(orderNo1).seckillId(seckillId)
                        .goodsId(seckillVO.getGoodsId()).goodsName(goods.getGoodsName()).goodsCoverImg(goods.getGoodsCoverImg())
                        .sellingPrice(seckillVO.getSeckillPrice()).goodsCount(1).build();
                orderItemMapper.insert(orderItem);
                return orderNo1;
            });
            return Result.success("秒杀订单创建成功",orderNo);
        }
    }

    private Long doSeckill(String seckillId, String userId) {
        // 构造两个Key
        String stockKey = String.format(Constant.SECKILL_STOCK_NUM_KEY, seckillId);
        String userRecordKey = String.format(Constant.SECKILL_USER_RECORD_KEY, userId, seckillId);

        List<String> keys = Arrays.asList(stockKey, userRecordKey);

        // 执行脚本
        // ARGV[1] = userId, ARGV[2] = recordExpireSeconds
        Long result = stringRedisTemplate.execute(
                seckillScript,
                keys
        );
        return result;
    }
}
