/**
 * 严肃声明：
 * 开源版本请务必保留此注释头信息，若删除我方将保留所有法律责任追究！
 * 本系统已申请软件著作权，受国家版权局知识产权以及国家计算机软件著作权保护！
 * 可正常分享和学习源码，不得用于违法犯罪活动，违者必究！
 * Copyright (c) 2019-2020 十三 all rights reserved.
 * 版权所有，侵权必究！
 */
package com.cs.controller.user;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cs.common.HttpStatusEnum;
import com.cs.common.Result;
import com.cs.entity.AdminUser;
import com.cs.entity.MallUser;
import com.cs.service.AdminUserService;
import com.cs.service.MallUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

/**
 * @author 13
 * @qq交流群 791509631
 * @email 2449207463@qq.com
 * @link https://github.com/newbee-ltd
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private MallUserService mallUserService;


    @PostMapping(value = "/login")
    public Result<String> login(@RequestParam("userName") String userName,
                                @RequestParam("password") String password,
                                @RequestParam("verifyCode") String verifyCode,
                                HttpSession session) {
        if (StringUtils.isEmpty(verifyCode)) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), "验证码为空");
        }
        if (StringUtils.isEmpty(userName) || StringUtils.isEmpty(password)) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), "用户名或密码不能为空");
        }
        Object obj = session.getAttribute("captcha");
        String kaptchaCode = obj == null ? null : obj.toString();
        if (kaptchaCode==null || !StringUtils.equalsIgnoreCase(kaptchaCode, verifyCode)) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(), "验证码错误");
        }
        session.removeAttribute("captcha");
        LambdaQueryWrapper<MallUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MallUser::getLoginName, userName).eq(MallUser::getPasswordMd5, password);
        MallUser user = mallUserService.getOne(queryWrapper);
        if (user != null) {
            session.setAttribute("userId", user.getUserId());
            // session.setMaxInactiveInterval(60 * 60 * 2);
            return Result.success("登录成功",null);
        } else {
            return Result.fail(HttpStatusEnum.PERMISSION_DENIED.getCode(), "用户名或密码错误");
        }
    }

    @PostMapping("/profile/password")
    public Result<String> passwordUpdate(@RequestParam("originalPassword") String oldPassword,
                                 @RequestParam("newPassword") String newPassword, HttpSession session) {
        if (StringUtils.isEmpty(oldPassword) || StringUtils.isEmpty(newPassword)) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"参数不能为空");
        }
        if (oldPassword.equals(newPassword)) {
            return Result.fail(HttpStatusEnum.PARAM_ERROR.getCode(),"新旧密码不能相同");
        }
        Integer userId = (Integer) session.getAttribute("userId");
        LambdaUpdateWrapper<MallUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MallUser::getUserId, userId)
                .set(MallUser::getPasswordMd5, newPassword);
        mallUserService.update(null, updateWrapper) ;
        // 修改成功后清空session中的数据，前端控制跳转至登录页
        session.removeAttribute("userId");
        return Result.success("修改密码成功",null);
    }


    @GetMapping("/logout")
    public Result<String> logout(HttpSession session) {
        if (session != null) {
            session.invalidate();   // 彻底销毁会话
        }
        return Result.success("logout success",null);
    }
}
//TODO 将 Session 存储到 Redis（Spring Session + Redis），并实现“一个用户只保留最新一个 Session”的逻辑：
//当新设备登录时，从 Redis 中查询该用户已有的 Session ID 并删除，只保留最新设备的 Session。