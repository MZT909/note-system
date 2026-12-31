package com.mzt.note.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mzt.note.common.BusinessException;
import com.mzt.note.dto.LoginDTO;
import com.mzt.note.dto.RegisterDTO;
import com.mzt.note.entity.User;
import com.mzt.note.mapper.UserMapper;
import com.mzt.note.util.JwtUtil;
import com.mzt.note.util.UserContext;
import com.mzt.note.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * 用户注册 / 登录 / 获取当前登录用户
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    /** 密码加盐：数据库中保存 MD5(明文密码 + 盐) */
    private static final String PASSWORD_SALT = "mzt-note";

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public void register(RegisterDTO dto) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encrypt(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));
        if (user == null || !user.getPassword().equalsIgnoreCase(encrypt(dto.getPassword()))) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname());
    }

    /**
     * 获取当前登录用户信息（不返回密码）
     */
    public User currentUser() {
        User user = userMapper.selectById(UserContext.get());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    private String encrypt(String rawPassword) {
        return DigestUtils.md5DigestAsHex((rawPassword + PASSWORD_SALT).getBytes(StandardCharsets.UTF_8));
    }
}
