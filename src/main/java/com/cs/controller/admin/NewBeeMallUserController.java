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
import com.cs.entity.MallUser;
import com.cs.service.MallUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class NewBeeMallUserController {

    @Resource
    private MallUserService mallUserService;

    /**
     * 用户禁用与解除禁用(0-未锁定 1-已锁定)
     */
    @RequestMapping(value = "/users/lock/{lockStatus}", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> delete(@RequestBody List<Integer> ids, @PathVariable int lockStatus) {
        if (ids.isEmpty()) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),  HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        if (lockStatus != 0 && lockStatus != 1) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),  HttpStatusEnum.PARAM_ERROR.getMessage());
        }
        LambdaUpdateWrapper<MallUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(MallUser::getUserId,ids).set(MallUser::getLockedFlag, lockStatus);
        mallUserService.update(wrapper);
        return Result.success("更改状态成功",null);
    }
}
