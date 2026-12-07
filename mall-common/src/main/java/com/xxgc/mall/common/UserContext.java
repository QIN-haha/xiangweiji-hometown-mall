package com.xxgc.mall.common;

/**
 * 当前登录用户上下文。
 *
 * @author 秦建业
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getUserId();
    }

    public static String getRole() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getRole();
    }

    public static String getRealName() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getRealName();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static class LoginUser {
        private Long userId;
        private String username;
        private String role;
        private String realName;

        public LoginUser() {
        }

        public LoginUser(Long userId, String username, String role, String realName) {
            this.userId = userId;
            this.username = username;
            this.role = role;
            this.realName = realName;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getRealName() {
            return realName;
        }

        public void setRealName(String realName) {
            this.realName = realName;
        }
    }
}
