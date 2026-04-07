package com.cs.controller.admin;


import com.cs.common.Constant;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.Seckill;
import com.cs.service.SeckillService;

import com.cs.task.SeckillRedisCache;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;



@Controller
@RequestMapping("admin")
public class NewBeeMallSeckillController {

    @Autowired
    private SeckillService seckillService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 保存
     */
    @ResponseBody
    @PostMapping("/seckill/save")//由定时任务扫描加载吧，这边就不管了
    public Result<String> save(@RequestBody Seckill Seckill) {
        if (Seckill == null || Seckill.getGoodsId() < 1 || Seckill.getSeckillNum() < 1 || Seckill.getSeckillPrice() < 1) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }
         seckillService.save(Seckill);
        return Result.success("保存成功",null);
    }

    /**
     * 更新
     */
    @PostMapping("/seckill/update")
    @ResponseBody
    public Result update(@RequestBody Seckill seckill) {   //注意，更新秒杀活动，有可能是提前截止什么的，还要删除Redis
        if (seckill == null || seckill.getSeckillId() == null || seckill.getGoodsId() < 1 || seckill.getSeckillNum() < 1 || seckill.getSeckillPrice() < 1) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        if(redisTemplate.hasKey(Constant.SECKILL_CACHE_VO_KEY + seckill.getSeckillId())) {
            redisTemplate.delete(Constant.SECKILL_CACHE_VO_KEY+seckill.getSeckillId());
            redisTemplate.delete(Constant.SECKILL_CACHE_NUM_KEY+seckill.getSeckillId());
        }
        seckillService.updateById(seckill);
        return Result.success("更新成功",null);
    }


    /**
     * 删除
     */
    @DeleteMapping("/seckill/{id}")
    @ResponseBody
    public Result delete(@PathVariable Long id) {
        if(redisTemplate.hasKey(Constant.SECKILL_CACHE_VO_KEY + id)) {
            redisTemplate.delete(Constant.SECKILL_CACHE_VO_KEY+id);
            redisTemplate.delete(Constant.SECKILL_CACHE_NUM_KEY+id);
        }
        seckillService.removeById(id);
        return Result.success("删除成功",null);
    }
}

//秒杀活动瞬间会有大量用户同时抢购，如果直接操作数据库（如 UPDATE seckill SET stock = stock - 1 WHERE ...），
// 数据库的磁盘 I/O 和行锁机制会成为严重瓶颈，可能导致响应缓慢甚至系统崩溃。
// 而 Redis 是基于内存的，读写速度比数据库快几个数量级（微秒级 vs 毫秒级），能轻松支撑数万甚至数十万 QPS。
//
//2. 防止超卖
//Redis 提供了原子操作（如 DECR、INCR），可以在不引入锁的情况下安全地扣减库存。
// 代码中在保存秒杀商品时，将库存 seckillNum 预热到 Redis（SECKILL_GOODS_STOCK_KEY + seckillId），
// 后续用户下单时，先在 Redis 中原子扣减库存，扣减成功后再异步创建订单、最终同步到数据库。这样能确保库存准确，避免超卖。
