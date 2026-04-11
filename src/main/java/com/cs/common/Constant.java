package com.cs.common;



public final class Constant {
   private static final String PREFIX = "seckill";
   private static final String CACHE = "cache";

   public static final String SECKILL_VO_KEY = PREFIX+":"+CACHE+":vo:%s";
   public static final String SECKILL_STOCK_NUM_KEY = PREFIX+":"+CACHE+":stock:%s";
   public static final String SECKILL_USER_RECORD_KEY = PREFIX+":"+CACHE+":user:%s:%s";//用户加秒杀活动

   public static final String SECRET_KEY = "qgyhjkfdsj";
}
