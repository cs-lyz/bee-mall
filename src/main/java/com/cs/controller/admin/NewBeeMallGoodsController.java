/**
 * 严肃声明：
 * 开源版本请务必保留此注释头信息，若删除我方将保留所有法律责任追究！
 * 本系统已申请软件著作权，受国家版权局知识产权以及国家计算机软件著作权保护！
 * 可正常分享和学习源码，不得用于违法犯罪活动，违者必究！
 * Copyright (c) 2019-2020 十三 all rights reserved.
 * 版权所有，侵权必究！
 */
package com.cs.controller.admin;


import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.Goods;
import com.cs.entity.GoodsCategory;
import com.cs.service.GoodsCategoryService;
import com.cs.service.GoodsService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;


@RestController
@RequestMapping("/admin")
public class NewBeeMallGoodsController {

    @Resource
    private GoodsService goodsService;
    @Resource
    private GoodsCategoryService goodsCategoryService;


    /**
     * 添加
     */
    @RequestMapping(value = "/goods/save", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> save(@RequestBody Goods goods) {
        if (StringUtils.isEmpty(goods.getGoodsName())
                || StringUtils.isEmpty(goods.getGoodsIntro())
                || StringUtils.isEmpty(goods.getTag())
                || Objects.isNull(goods.getOriginalPrice())
                || Objects.isNull(goods.getGoodsCategoryId())
                || Objects.isNull(goods.getSellingPrice())
                || Objects.isNull(goods.getStockNum())
                || Objects.isNull(goods.getGoodsSellStatus())
                || StringUtils.isEmpty(goods.getGoodsCoverImg())
                || StringUtils.isEmpty(goods.getGoodsDetailContent())) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),  HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        goodsService.save(goods);
       return Result.success("保存成功",null);
    }


    /**
     * 修改
     */
    @RequestMapping(value = "/goods/update", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> update(@RequestBody Goods goods) {
        if (Objects.isNull(goods.getGoodsId())
                || StringUtils.isEmpty(goods.getGoodsName())
                || StringUtils.isEmpty(goods.getGoodsIntro())
                || StringUtils.isEmpty(goods.getTag())
                || Objects.isNull(goods.getOriginalPrice())
                || Objects.isNull(goods.getSellingPrice())
                || Objects.isNull(goods.getGoodsCategoryId())
                || Objects.isNull(goods.getStockNum())
                || Objects.isNull(goods.getGoodsSellStatus())
                || StringUtils.isEmpty(goods.getGoodsCoverImg())
                || StringUtils.isEmpty(goods.getGoodsDetailContent())) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),  HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        goodsService.updateById(goods);
        return Result.success("修改成功",null);
    }

    /**
     * 详情
     */
    @GetMapping("/goods/info/{id}")
    @ResponseBody
    public Result<Goods> info(@PathVariable("id") Long id) {
        Goods goods = goodsService.getById(id);
        return Result.success("查询成功",goods);
    }

    /**
     * 批量修改销售状态
     */
    @RequestMapping(value = "/goods/status/{sellStatus}", method = RequestMethod.PUT)
    @ResponseBody
    public Result<String> updateSellStatus(@RequestBody List<Long> ids, @PathVariable("sellStatus") int sellStatus) {
        if (ids.isEmpty()) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),  HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        if (sellStatus !=0 && sellStatus != 1) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),  HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        LambdaUpdateWrapper<Goods> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Goods::getGoodsId, ids).set(Goods::getGoodsSellStatus, sellStatus);
        goodsService.update(updateWrapper);
        return Result.success("修改成功",null);
    }

}
