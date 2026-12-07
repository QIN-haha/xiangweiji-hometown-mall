import axios from "axios";
import { ElMessage } from "element-plus";

const request = axios.create({
  baseURL: "/api",
  timeout: 15000,
});

function handleUnauthorized(message) {
  localStorage.removeItem("mall_token");
  localStorage.removeItem("mall_user");
  ElMessage.warning(message || "登录已过期，请重新登录");

  const redirect = location.hash.replace(/^#/, "") || "/";
  if (redirect.indexOf("/login") === 0) {
    return;
  }
  window.dispatchEvent(new CustomEvent("mall:unauthorized", { detail: { redirect } }));
}

request.interceptors.request.use((config) => {
  const token = localStorage.getItem("mall_token");
  if (token) {
    config.headers.Authorization = "Bearer " + token;
  }
  return config;
});

request.interceptors.response.use(
  (response) => {
    const body = response.data;
    if (body && typeof body.code === "number") {
      if (body.code === 200) {
        return body;
      }
      if (body.code === 401) {
        handleUnauthorized(body.msg);
        return Promise.reject(new Error(body.msg));
      }
      ElMessage.error(body.msg || "操作失败");
      return Promise.reject(new Error(body.msg || "操作失败"));
    }
    return body;
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      handleUnauthorized(error.response.data && error.response.data.msg);
      return Promise.reject(error);
    }
    const msg = error.response && error.response.data && error.response.data.msg;
    ElMessage.error(msg || "网络异常，请稍后重试");
    return Promise.reject(error);
  }
);

export default request;
