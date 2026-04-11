package com.cs.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cs.common.Constant;
import com.cs.entity.Seckill;
import com.cs.service.SeckillService;
import com.cs.vo.SeckillVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
//秒杀商品修改要删除Redis缓存
@Component
public class SeckillRedisCache {
    @Autowired
    private SeckillService seckillService;
    @Autowired
    RedisTemplate<String,Object> redisTemplate;
    @Scheduled(cron = "0 0/1 * * * ?")
    public void timerCache(){
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Seckill> wrapper = new LambdaQueryWrapper<>();
        // 预热“当前有效”的秒杀：未删除、已启用、未预热、未结束
        wrapper.eq(Seckill::getIsDeleted, false)
                .eq(Seckill::getSeckillStatus, true)
                .gt(Seckill::getSeckillEnd, now)   // 结束时间 > 当前时间（未结束）
                .le(Seckill::getSeckillBegin, now.plusMinutes(600)); // 开始时间 <= 未来5分钟

        List<Seckill> seckills = seckillService.list(wrapper);
        for (Seckill seckill : seckills) {
            //看查出来的seckill在Redis里面缓存了没有
            if(redisTemplate.hasKey(String.format(Constant.SECKILL_STOCK_NUM_KEY,seckill.getSeckillId()))) {
                continue;
            }
            //ok,在Redis里没缓存，怎么办，存呗  存什么
            SeckillVO seckillVO = new SeckillVO();
            BeanUtils.copyProperties(seckill, seckillVO);
            Duration ttl = Duration.between(LocalDateTime.now(ZoneId.systemDefault()), seckill.getSeckillEnd());
            redisTemplate.opsForValue().set(String.format(Constant.SECKILL_VO_KEY,seckill.getSeckillId())
                    , seckillVO, ttl);
            redisTemplate.opsForValue().set(String.format(Constant.SECKILL_STOCK_NUM_KEY,seckill.getSeckillId()), seckill.getSeckillNum(), ttl);
        }
    }
      public  void deleteCache(Long SeckillId){
        redisTemplate.delete(String.format(Constant.SECKILL_VO_KEY,SeckillId));
        redisTemplate.delete(String.format(Constant.SECKILL_STOCK_NUM_KEY,SeckillId));
     }
}
