package com.cs.controller.user;

import com.cs.common.Constant;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.service.SeckillService;
import com.cs.tool.secretKeyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;

import static com.cs.common.Constant.SECKILL_USER_RECORD_KEY;
import static com.cs.common.Constant.SECKILL_VO_KEY;

@RestController
@RequestMapping("/seckill")
public class seckillController {


    @Autowired
    SeckillService seckillService;
    @Autowired
    RedisTemplate<String,Object> redisTemplate;


//    获取当前服务器时间   与前端时间保持同步
    @RequestMapping("/time")
    public Result<LocalDateTime> seckillTime(){
        return Result.success("当前时间为：",LocalDateTime.now());
    }

//    判断秒杀商品 库存
    @RequestMapping("/stocks")
    public Result<Integer> stocks(@RequestParam Long seckillId){
        Integer nums= (Integer) redisTemplate.opsForValue().get(String.format(Constant.SECKILL_STOCK_NUM_KEY,seckillId));
        if(nums==null ||nums<=0){
            return Result.success("秒杀不存在或未开始",null);
        }
        return Result.success("秒杀数量为：",nums);
    }

//    获取秒杀密钥
    @RequestMapping("/key")
    public Result<String> getKey(@RequestParam Long seckillId){
        Integer nums= (Integer) redisTemplate.opsForValue().get(String.format(Constant.SECKILL_STOCK_NUM_KEY,seckillId));
        if(nums==null ||nums<=0){
            return Result.fail(HttpStatusEnum.PERMISSION_DENIED.getCode(), "秒杀不存在或未开始");
        }
        String key=secretKeyUtil.getKey(seckillId+Constant.SECRET_KEY);
        return Result.success("秒杀数量为：",key);
    }
//    秒杀商品下单 (限购一件)
    @RequestMapping("/seckillExecute")
    public Result<String> secKill(HttpSession session,Long seckillId,@RequestParam String key){
        Long  userId = (Long)session.getAttribute("userId");
        //先判断key合理不合理
        if(!key.equals(secretKeyUtil.getKey(seckillId+Constant.SECRET_KEY))){
            return Result.fail(HttpStatusEnum.TOKEN_MISSING.getCode(), "下单异常");
        }
        return seckillService.execute(userId,seckillId);
    }
}
