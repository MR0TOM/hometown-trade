package com.hometown.service.auth;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.common.security.JwtUtil;
import com.hometown.common.security.LoginUser;
import com.hometown.common.security.RoleConst;
import com.hometown.common.util.PasswordUtil;
import com.hometown.domain.dto.LoginDTO;
import com.hometown.domain.dto.RegisterDTO;
import com.hometown.domain.entity.Role;
import com.hometown.domain.entity.Shop;
import com.hometown.domain.entity.User;
import com.hometown.domain.entity.UserRole;
import com.hometown.domain.vo.LoginVO;
import com.hometown.domain.vo.UserVO;
import com.hometown.dao.mapper.RoleMapper;
import com.hometown.dao.mapper.ShopMapper;
import com.hometown.dao.mapper.UserMapper;
import com.hometown.dao.mapper.UserRoleMapper;
import com.hometown.service.captcha.CaptchaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 认证服务：注册、登录、当前用户信息。
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final ShopMapper shopMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final CaptchaService captchaService;
    private final JwtUtil jwtUtil;

    public LoginVO login(LoginDTO dto) {
        if (!captchaService.verify(dto.getCaptchaKey(), dto.getCaptchaCode())) {
            throw new BizException(ResultCode.CAPTCHA_ERROR);
        }
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ResultCode.USER_DISABLED);
        }
        return buildLogin(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        if (!captchaService.verify(dto.getCaptchaKey(), dto.getCaptchaCode())) {
            throw new BizException(ResultCode.CAPTCHA_ERROR);
        }
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BizException(ResultCode.USERNAME_EXISTS);
        }
        if (dto.getPhone() != null && !dto.getPhone().isBlank()) {
            Long phoneCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, dto.getPhone()));
            if (phoneCount > 0) {
                throw new BizException(ResultCode.PHONE_EXISTS);
            }
        }
        String role = RoleConst.USER.equals(dto.getRoleCode()) ? RoleConst.USER : RoleConst.SELLER;
        if (RoleConst.SELLER.equals(role) && (dto.getShopName() == null || dto.getShopName().isBlank())) {
            throw new BizException("商家注册需要填写店铺名称");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtil.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setRoleCode(role);
        user.setStatus(1);
        user.setAvatar(RoleConst.SELLER.equals(role) ? "/images/avatar-shop.png" : "/images/avatar-user.png");
        userMapper.insert(user);

        Role roleEntity = roleMapper.selectOne(new LambdaQueryWrapper<Role>().eq(Role::getCode, role));
        if (roleEntity != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleEntity.getId());
            userRoleMapper.insert(userRole);
        }

        if (RoleConst.SELLER.equals(role)) {
            Shop shop = new Shop();
            shop.setOwnerId(user.getId());
            shop.setName(dto.getShopName());
            shop.setProvince(dto.getProvince() == null ? "河南" : dto.getProvince());
            shop.setCity(dto.getCity() == null ? "洛阳" : dto.getCity());
            shop.setIntro("这家店主很懒，还没有填写简介~");
            shop.setLogo("/images/shop-default.jpg");
            shop.setStatus(0);
            shop.setRating(new BigDecimal("5.0"));
            shopMapper.insert(shop);
        }
        return buildLogin(user);
    }

    public UserVO currentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        return toVO(user);
    }

    private LoginVO buildLogin(User user) {
        Shop shop = shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getOwnerId, user.getId()));
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname(),
                user.getRoleCode(), shop == null ? null : shop.getId());
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generate(loginUser));
        vo.setExpireSeconds(jwtUtil.getExpireMillis() / 1000);
        vo.setUser(toVO(user));
        return vo;
    }

    public UserVO toVO(User user) {
        UserVO vo = UserVO.from(user);
        Shop shop = shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getOwnerId, user.getId()));
        if (shop != null) {
            vo.setShopId(shop.getId());
            vo.setShopName(shop.getName());
        }
        return vo;
    }
}
