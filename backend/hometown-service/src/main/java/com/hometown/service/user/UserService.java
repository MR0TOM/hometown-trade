package com.hometown.service.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hometown.common.api.PageResult;
import com.hometown.common.api.ResultCode;
import com.hometown.common.exception.BizException;
import com.hometown.common.security.RoleConst;
import com.hometown.common.util.PasswordUtil;
import com.hometown.domain.dto.PasswordDTO;
import com.hometown.domain.entity.User;
import com.hometown.domain.vo.UserVO;
import com.hometown.dao.mapper.UserMapper;
import com.hometown.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户服务：个人资料、改密、后台用户管理。
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final AuthService authService;

    public UserVO profile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        return authService.toVO(user);
    }

    public void updateProfile(Long userId, UserVO vo) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        user.setNickname(vo.getNickname());
        user.setPhone(vo.getPhone());
        user.setEmail(vo.getEmail());
        if (StringUtils.hasText(vo.getAvatar())) {
            user.setAvatar(vo.getAvatar());
        }
        userMapper.updateById(user);
    }

    public void changePassword(Long userId, PasswordDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        if (!PasswordUtil.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException(ResultCode.OLD_PASSWORD_ERROR);
        }
        user.setPassword(PasswordUtil.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    public PageResult<UserVO> page(int pageNum, int pageSize, String keyword, String roleCode) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(StringUtils.hasText(roleCode), User::getRoleCode, roleCode)
                .orderByDesc(User::getCreateTime);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getNickname, keyword));
        }
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectList(wrapper);
        PageInfo<User> info = new PageInfo<>(list);
        List<UserVO> rows = list.stream().map(authService::toVO).toList();
        return PageResult.of(info.getTotal(), pageNum, pageSize, rows);
    }

    public void updateStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        if (RoleConst.ADMIN.equals(user.getRoleCode())) {
            throw new BizException("不能禁用平台管理员账号");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }
}

