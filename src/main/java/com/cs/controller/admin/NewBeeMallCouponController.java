package com.cs.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.common.Result;
import com.cs.entity.Coupon;
import com.cs.mapper.CouponMapper;

import com.cs.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("admin")
public class NewBeeMallCouponController {

    @Autowired
    private CouponService couponService;

    @GetMapping("/coupon/list")
    public Result<Page<Coupon>> list(@RequestParam Map<String, Object> params) {
        long current = params.containsKey("page") ? Long.parseLong(params.get("page").toString()) : 1;
        long size = params.containsKey("limit") ? Long.parseLong(params.get("limit").toString()) : 10;
        Page<Coupon> page = new Page<>(current, size);
        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<>();
        Page<Coupon> CouponPage = couponService.page(page,queryWrapper);
        return Result.success("查询成功",CouponPage);
    }

    /**
     * 保存
     */
    @PostMapping("/coupon/save")
    public Result<String> save(@RequestBody Coupon coupon) {
        couponService.save(coupon);
        return Result.success("保存成功",null);
    }

    /**
     * 更新
     */
    @PostMapping("/coupon/update")
    public Result<String> update(@RequestBody Coupon coupon) {
        coupon.setUpdateTime(new Date());
        couponService.updateById(coupon);
        return Result.success("更新成功",null);
    }

    /**
     * 详情
     */
    @GetMapping("/coupon/{id}")
    public Result<Coupon> Info(@PathVariable("id") Long id) {
         return Result.success("查询成功",couponService.getById(id));
    }

    /**
     * 删除
     */
    @DeleteMapping("/coupon/{id}")
    public Result delete(@PathVariable Long id) {
        couponService.removeById(id);
        return Result.success("删除成功",couponService.getById(id));
    }
}
