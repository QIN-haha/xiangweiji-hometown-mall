package com.xxgc.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxgc.mall.common.BizException;
import com.xxgc.mall.common.JwtUtil;
import com.xxgc.mall.common.ResultCode;
import com.xxgc.mall.common.RoleConst;
import com.xxgc.mall.domain.dto.LoginDTO;
import com.xxgc.mall.domain.dto.LoginVO;
import com.xxgc.mall.domain.dto.PasswordDTO;
import com.xxgc.mall.domain.dto.ProfileDTO;
import com.xxgc.mall.domain.dto.RegisterDTO;
import com.xxgc.mall.domain.entity.Shop;
import com.xxgc.mall.domain.entity.SysUser;
import com.xxgc.mall.domain.mapper.ShopMapper;
import com.xxgc.mall.domain.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 注册、登录与当前用户信息。
 *
 * @author 秦建业
 */
@Service
public class AuthService extends ServiceImpl<SysUserMapper, SysUser> {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Resource
    private ShopMapper shopMapper;

    public SysUser getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
    }

    public LoginVO login(LoginDTO dto) {
        SysUser user = getByUsername(dto.getUsername());
        boolean matched = user != null && passwordMatched(dto.getPassword(), user.getPassword());
        if (!matched) {
            throw new BizException(ResultCode.LOGIN_ERROR);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ResultCode.ACCOUNT_DISABLED);
        }
        if (!isBcrypt(user.getPassword())) {
            user.setPassword(encoder.encode(dto.getPassword()));
            updateById(user);
        }
        return buildLoginVO(user);
    }

    public void register(RegisterDTO dto) {
        if (getByUsername(dto.getUsername()) != null) {
            throw new BizException(ResultCode.USERNAME_EXISTS);
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setNickname(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(RoleConst.BUYER);
        user.setStatus(1);
        user.setAvatar("/images/avatar/default.svg");
        save(user);
    }

    public LoginVO buildLoginVO(SysUser user) {
        LoginVO vo = new LoginVO();
        vo.setToken(JwtUtil.createToken(user.getId(), user.getUsername(), user.getRole(), user.getRealName()));
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setAvatar(user.getAvatar());
        if (RoleConst.MERCHANT.equals(user.getRole())) {
            Shop shop = shopMapper.selectOne(new LambdaQueryWrapper<Shop>().eq(Shop::getUserId, user.getId()));
            if (shop != null) {
                vo.setShopId(shop.getId());
                vo.setShopStatus(shop.getStatus());
            }
        }
        return vo;
    }

    public SysUser requireUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        return user;
    }

    public String encode(String raw) {
        return encoder.encode(raw);
    }

    public boolean matches(String raw, String encoded) {
        return encoded != null && encoder.matches(raw, encoded);
    }

    public SysUser updateProfile(Long userId, ProfileDTO dto) {
        SysUser user = requireUser(userId);
        user.setRealName(dto.getRealName());
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        if (dto.getAvatar() != null && !dto.getAvatar().isEmpty()) {
            user.setAvatar(dto.getAvatar());
        }
        updateById(user);
        return user;
    }

    public void changePassword(Long userId, PasswordDTO dto) {
        SysUser user = requireUser(userId);
        if (!passwordMatched(dto.getOldPassword(), user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        user.setPassword(encoder.encode(dto.getNewPassword()));
        updateById(user);
    }

    private boolean passwordMatched(String raw, String stored) {
        if (raw == null || stored == null) {
            return false;
        }
        return isBcrypt(stored) ? encoder.matches(raw, stored) : raw.equals(stored);
    }

    private boolean isBcrypt(String value) {
        return value != null && value.startsWith("$2");
    }
}
