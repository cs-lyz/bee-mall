/**
 * 严肃声明：
 * 开源版本请务必保留此注释头信息，若删除我方将保留所有法律责任追究！
 * 本系统已申请软件著作权，受国家版权局知识产权以及国家计算机软件著作权保护！
 * 可正常分享和学习源码，不得用于违法犯罪活动，违者必究！
 * Copyright (c) 2019-2020 十三 all rights reserved.
 * 版权所有，侵权必究！
 */
package com.cs.controller.admin;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.GoodsCategory;

import com.cs.entity.Seckill;
import com.cs.service.GoodsCategoryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @author 13
 * @qq交流群 791509631
 * @email 2449207463@qq.com
 * @link https://github.com/newbee-ltd
 */
@RestController
@RequestMapping("/admin")
public class NewBeeMallGoodsCategoryController {

    @Resource
    private GoodsCategoryService  goodsCategoryService;



    /**
     * 列表
     */
    @RequestMapping(value = "/categories/list", method = RequestMethod.GET)
    @ResponseBody
    public Result<Page<GoodsCategory>> list(@RequestParam Map<String, Object> params) {
        if (StringUtils.isEmpty((CharSequence) params.get("page")) ||
                StringUtils.isEmpty((CharSequence) params.get("limit")) ||
                StringUtils.isEmpty((CharSequence) params.get("categoryLevel")) ||
                StringUtils.isEmpty((CharSequence) params.get("parentId"))) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }

        Page<GoodsCategory> page = new Page<>((Integer) params.get("page"), (Integer) params.get("limit"));
        LambdaQueryWrapper<GoodsCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GoodsCategory::getParentId, params.get("parentId"))
                .eq(GoodsCategory::getCategoryLevel, params.get("categoryLevel"));
        Page<GoodsCategory> page1 = goodsCategoryService.page(page, queryWrapper);
        return Result.success("查询成功",page1);
    }

    /**
     * 列表
     */
    @RequestMapping(value = "/categories/listForSelect", method = RequestMethod.GET)
    public Result<List<GoodsCategory>> listForSelect(@RequestParam("categoryId") Long categoryId) {
        GoodsCategory goodsCategory=goodsCategoryService.getById(categoryId);
        if(goodsCategory==null || goodsCategory.getCategoryLevel()==3){//三级分类是商品了
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        List<GoodsCategory> goodsCategoryList=null;
        LambdaQueryWrapper<GoodsCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GoodsCategory::getParentId, categoryId);
        if(goodsCategory.getCategoryLevel()==2){
            //查询下面的所有三级分类  查谁的parentId是categoryId

            goodsCategoryList=goodsCategoryService.list(queryWrapper);
            return Result.success("查询子分类成功",goodsCategoryList);
        }
        else { //一级分类
            //查询所有二级分类
            goodsCategoryList=goodsCategoryService.list(queryWrapper);
            //和第一个二级分类的所有三级分类
            if (CollectionUtils.isEmpty(goodsCategoryList)) {
                return Result.success("该一级分类下暂无二级分类", Collections.emptyList());
            }
            GoodsCategory goodsCategory1= goodsCategoryList.get(0);
            LambdaQueryWrapper<GoodsCategory> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(GoodsCategory::getParentId, goodsCategory1.getCategoryId());
            goodsCategoryList.addAll(goodsCategoryService.list(queryWrapper1));
            return Result.success("查询子分类成功",goodsCategoryList);
        }
    }

    /**
     * 添加
     */
    @RequestMapping(value = "/categories/save", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> save(@RequestBody GoodsCategory goodsCategory) {
        if (Objects.isNull(goodsCategory.getCategoryLevel())
                || StringUtils.isEmpty(goodsCategory.getCategoryName())
                || Objects.isNull(goodsCategory.getParentId())
                || Objects.isNull(goodsCategory.getCategoryRank())) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        goodsCategoryService.save(goodsCategory);
        return Result.success("新增成功",null);
    }


    /**
     * 修改
     */
    @RequestMapping(value = "/categories/update", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> update(@RequestBody GoodsCategory goodsCategory) {
        if (Objects.isNull(goodsCategory.getCategoryId())
                || Objects.isNull(goodsCategory.getCategoryLevel())
                || StringUtils.isEmpty(goodsCategory.getCategoryName())
                || Objects.isNull(goodsCategory.getParentId())
                || Objects.isNull(goodsCategory.getCategoryRank())) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        goodsCategoryService.updateById(goodsCategory);
        return Result.success("更新成功",null);
    }

    /**
     * 详情
     */
    @GetMapping("/categories/info/{id}")
    @ResponseBody
    public Result<GoodsCategory> info(@PathVariable("id") Long id) {
        GoodsCategory goodsCategory = goodsCategoryService.getById(id);
        if (goodsCategory == null) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        return Result.success("查询成功",goodsCategory);
    }

    /**
     * 分类删除
     */
    @RequestMapping(value = "/categories/delete", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> delete(@RequestBody Integer[] ids) {
        if (ids.length < 1) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        goodsCategoryService.removeByIds(Arrays.asList(ids));
        return Result.success("删除成功",null);
    }


}
