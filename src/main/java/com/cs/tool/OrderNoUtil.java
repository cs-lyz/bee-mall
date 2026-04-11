package com.cs.tool;

import org.apache.commons.lang3.RandomStringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;

// 电商订单号生成工具类示例
public class OrderNoUtil {
    
    private static final String PREFIX = "OD"; // Order
    
    public static String generateOrderNo() {
        // 1. 精确到秒的时间戳 (14位)
        String dateTime = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        
        // 2. 生成4位随机字符 (防并发冲突 + 防伪校验)
        String randomStr = RandomStringUtils.randomAlphanumeric(4).toUpperCase();
        
        // 结果示例: OD20260409143021A8B3
        return PREFIX + dateTime + randomStr;
    }
}