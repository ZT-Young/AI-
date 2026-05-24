package com.ecommerce.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.ErrorCode;
import com.ecommerce.common.PageResult;
import com.ecommerce.dto.LoginDTO;
import com.ecommerce.dto.RegisterDTO;
import com.ecommerce.entity.User;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.repository.UserMapper;
import com.ecommerce.service.UserService;
import com.ecommerce.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(RegisterDTO dto) {
        // 验证码验证（固定为8888）
        if (!"8888".equals(dto.getVerifyCode())) {
            throw new BusinessException(ErrorCode.VERIFY_CODE_ERROR);
        }

        // 手机号格式验证
        if (!isValidPhone(dto.getPhone())) {
            throw new BusinessException(ErrorCode.PHONE_FORMAT_ERROR);
        }

        // 检查用户名是否已存在
        if (lambdaQuery().eq(User::getUsername, dto.getUsername()).exists()) {
            throw new BusinessException(ErrorCode.USER_EXISTS);
        }
        // 检查手机号是否已存在
        if (lambdaQuery().eq(User::getPhone, dto.getPhone()).exists()) {
            throw new BusinessException(ErrorCode.PHONE_EXISTS);
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : "用户" + dto.getPhone().substring(7));
        user.setStatus(1);
        user.setMemberLevel(1);
        user.setPoints(0);
        save(user);

        // 自动登录
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);
        vo.setToken(token);
        return vo;
    }

    @Override
    public UserVO login(LoginDTO dto) {
        User user;
        if (dto.getLoginType() != null && dto.getLoginType() == 2) {
            // 手机验证码登录
            // 验证码验证（固定为8888）
            if (!"8888".equals(dto.getVerifyCode())) {
                throw new BusinessException(ErrorCode.VERIFY_CODE_ERROR);
            }

            // 手机号格式验证
            if (!isValidPhone(dto.getPhone())) {
                throw new BusinessException(ErrorCode.PHONE_FORMAT_ERROR);
            }

            user = lambdaQuery().eq(User::getPhone, dto.getPhone()).one();

            // 用户不存在则自动注册
            if (user == null) {
                user = new User();
                user.setUsername("user_" + dto.getPhone().substring(7));
                user.setPassword(BCrypt.hashpw("123456"));
                user.setPhone(dto.getPhone());
                user.setNickname("用户" + dto.getPhone().substring(7));
                user.setStatus(1);
                user.setMemberLevel(1);
                user.setPoints(0);
                save(user);
            }
        } else {
            // 用户名密码登录
            if (dto.getUsername() == null || dto.getUsername().isEmpty()) {
                throw new BusinessException(ErrorCode.VALIDATE_FAILED.getCode(), "用户名不能为空");
            }
            if (dto.getPassword() == null || dto.getPassword().isEmpty()) {
                throw new BusinessException(ErrorCode.VALIDATE_FAILED.getCode(), "密码不能为空");
            }

            user = lambdaQuery().eq(User::getUsername, dto.getUsername()).one();
            if (user == null) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
                throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
            }
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        // 更新登录时间
        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        // Sa-Token登录
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();

        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);
        vo.setToken(token);
        return vo;
    }

    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        // 手机号：11位数字，以1开头
        return phone.matches("^1[3-9]\\d{9}$");
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return BeanUtil.copyProperties(user, UserVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, User user) {
        lambdaUpdate()
                .eq(User::getId, userId)
                .set(user.getNickname() != null, User::getNickname, user.getNickname())
                .set(user.getAvatar() != null, User::getAvatar, user.getAvatar())
                .set(user.getPhone() != null, User::getPhone, user.getPhone())
                .set(user.getEmail() != null, User::getEmail, user.getEmail())
                .set(user.getGender() != null, User::getGender, user.getGender())
                .set(user.getBirthday() != null, User::getBirthday, user.getBirthday())
                .update();
    }

    @Override
    public PageResult<User> getUserList(Integer pageNum, Integer pageSize, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);

        Page<User> page = page(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), page.getRecords(), pageNum, pageSize);
    }

    @Override
    public User getByOpenid(String openid) {
        return lambdaQuery().eq(User::getWechatOpenid, openid).one();
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
        }
        user.setPassword(BCrypt.hashpw(newPassword));
        updateById(user);
    }
}
