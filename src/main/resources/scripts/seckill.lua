-- seckill.lua
-- KEYS[1]: 库存Key (seckill:cache:stock:{seckillId})
-- KEYS[2]: 用户记录Key (seckill:cache:user:{userId}:{seckillId})

-- 1. 检查用户是否已参与
local exists = redis.call('EXISTS', KEYS[2])
if exists == 1 then
    return -1  -- 重复抢购
end
-- 2. 获取当前库存
local stock = tonumber(redis.call('GET', KEYS[1]) or "0")
if stock <= 0 then
    return -2  -- 库存不足
end
-- 3. 扣减库存
redis.call('DECR', KEYS[1])
-- 4. 记录用户已参与（设置过期时间）
redis.call('SETEX', KEYS[2], 1)
-- 5. 返回成功标识（也可以是剩余库存）
return 1