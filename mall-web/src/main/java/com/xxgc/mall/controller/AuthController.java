package com.xxgc.mall.controller;

import com.xxgc.mall.common.ApiResponse;
import com.xxgc.mall.common.RoleConst;
import com.xxgc.mall.common.UserContext;
import com.xxgc.mall.domain.dto.LoginDTO;
import com.xxgc.mall.domain.dto.LoginVO;
import com.xxgc.mall.domain.dto.PasswordDTO;
import com.xxgc.mall.domain.dto.ProfileDTO;
import com.xxgc.mall.domain.dto.RegisterDTO;
import com.xxgc.mall.domain.entity.Shop;
import com.xxgc.mall.domain.entity.SysUser;
import com.xxgc.mall.service.AuthService;
import com.xxgc.mall.service.ShopService;
import com.xxgc.mall.web.CaptchaService;
import com.xxgc.mall.web.OperationLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 登录、注册与个人资料。
 *
 * @author 秦建业
 */
@Tag(name = "认证与个人中心")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    @Resource
    private ShopService shopService;

    @Resource
    private CaptchaService captchaService;

    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public ApiResponse<Map<String, Object>> captcha() {
        CaptchaService.Captcha captcha = captchaService.create();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("key", captcha.key);
        data.put("image", captcha.image);
        return ApiResponse.ok(data);
    }

    @Operation(summary = "登录")
    @OperationLog("用户登录")
    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        captchaService.verify(dto.getCaptchaKey(), dto.getCaptcha());
        return ApiResponse.ok("登录成功", authService.login(dto));
    }

    @Operation(summary = "买家注册")
    @OperationLog("买家注册")
    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return ApiResponse.ok("注册成功", null);
    }

    @Operation(summary = "当前登录用户")
    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        SysUser user = authService.requireUser(UserContext.getUserId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("nickname", user.getNickname());
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        data.put("avatar", user.getAvatar());
        data.put("role", user.getRole());
        data.put("status", user.getStatus());
        data.put("createTime", user.getCreateTime());
        if (RoleConst.MERCHANT.equals(user.getRole())) {
            Shop shop = shopService.myShop(user.getId());
            data.put("shopId", shop == null ? null : shop.getId());
            data.put("shopName", shop == null ? null : shop.getName());
            data.put("shopStatus", shop == null ? null : shop.getStatus());
        }
        return ApiResponse.ok(data);
    }

    @Operation(summary = "修改个人资料")
    @OperationLog("修改个人资料")
    @PutMapping("/profile")
    public ApiResponse<Void> updateProfile(@Valid @RequestBody ProfileDTO dto) {
        authService.updateProfile(UserContext.getUserId(), dto);
        return ApiResponse.ok("资料已更新", null);
    }

    @Operation(summary = "修改密码")
    @OperationLog("修改密码")
    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody PasswordDTO dto) {
        authService.changePassword(UserContext.getUserId(), dto);
        return ApiResponse.ok("密码已修改", null);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok("已退出登录", null);
    }
}
