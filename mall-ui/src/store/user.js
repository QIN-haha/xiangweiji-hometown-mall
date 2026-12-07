import { defineStore } from "pinia";
import { authApi } from "../api";

export const useUserStore = defineStore("user", {
  state: () => ({
    token: localStorage.getItem("mall_token") || "",
    profile: JSON.parse(localStorage.getItem("mall_user") || "null"),
  }),
  getters: {
    isLogin: (state) => Boolean(state.token),
    role: (state) => (state.profile ? state.profile.role : ""),
    isAdmin: (state) => state.profile && state.profile.role === "ADMIN",
    isMerchant: (state) => state.profile && state.profile.role === "MERCHANT",
    displayName: (state) =>
      state.profile
        ? state.profile.nickname || state.profile.realName || state.profile.username
        : "",
  },
  actions: {
    async login(form) {
      const res = await authApi.login(form);
      this.token = res.data.token;
      localStorage.setItem("mall_token", this.token);
      await this.loadProfile();
      return res.data;
    },
    async loadProfile() {
      const res = await authApi.me();
      this.profile = res.data;
      localStorage.setItem("mall_user", JSON.stringify(res.data));
      return res.data;
    },
    restore() {
      if (this.token && !this.profile) {
        this.loadProfile().catch(() => this.logout());
      }
    },
    setProfile(profile) {
      this.profile = { ...this.profile, ...profile };
      localStorage.setItem("mall_user", JSON.stringify(this.profile));
    },
    logout() {
      this.token = "";
      this.profile = null;
      localStorage.removeItem("mall_token");
      localStorage.removeItem("mall_user");
    },
  },
});
