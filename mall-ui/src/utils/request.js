import axios from "axios";
import { ElMessage } from "element-plus";

const request = axios.create({
  baseURL: "/api",
  timeout: 15000,
});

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
        localStorage.removeItem("mall_token");
        localStorage.removeItem("mall_user");
        ElMessage.warning(body.msg || "请先登录");
        if (location.hash.indexOf("/login") === -1) {
          location.hash = "#/login";
        }
        return Promise.reject(new Error(body.msg));
      }
      ElMessage.error(body.msg || "操作失败");
      return Promise.reject(new Error(body.msg || "操作失败"));
    }
    return body;
  },
  (error) => {
    const msg = error.response && error.response.data && error.response.data.msg;
    ElMessage.error(msg || "网络异常，请稍后重试");
    return Promise.reject(error);
  }
);

export default request;
