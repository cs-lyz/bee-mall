package com.cs.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.entity.AdminUser;
import com.cs.mapper.AdminUserMapper;
import org.springframework.stereotype.Service;

@Service
public class AdminUserService extends ServiceImpl<AdminUserMapper, AdminUser> {
}
