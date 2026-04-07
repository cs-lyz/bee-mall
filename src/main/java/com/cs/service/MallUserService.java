package com.cs.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cs.entity.MallUser;
import com.cs.mapper.MallUserMapper;
import org.springframework.stereotype.Service;

@Service
public class MallUserService extends ServiceImpl<MallUserMapper, MallUser> {
}
