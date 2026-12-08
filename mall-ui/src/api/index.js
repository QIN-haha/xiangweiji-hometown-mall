import request from "../utils/request";

export const authApi = {
  captcha: () => request.get("/auth/captcha"),
  login: (data) => request.post("/auth/login", data),
  register: (data) => request.post("/auth/register", data),
  me: () => request.get("/auth/me"),
  updateProfile: (data) => request.put("/auth/profile", data),
  changePassword: (data) => request.put("/auth/password", data),
};

export const productApi = {
  page: (params) => request.get("/products", { params }),
  hot: (limit = 8) => request.get("/products/hot", { params: { limit } }),
  newList: (limit = 8) => request.get("/products/new", { params: { limit } }),
  categories: () => request.get("/products/categories"),
  banners: () => request.get("/products/banners"),
  shops: (limit = 4) => request.get("/products/shops", { params: { limit } }),
  shopDetail: (id) => request.get("/products/shops/" + id),
  shopProducts: (id, params) => request.get("/products/shops/" + id + "/products", { params }),
  detail: (id) => request.get("/products/" + id),
  reviews: (id, params) => request.get("/products/" + id + "/reviews", { params }),
};

export const regionalApi = {
  provinces: () => request.get("/regional/provinces"),
  specialties: (province) => request.get("/regional/specialties", { params: { province } }),
  restaurants: (province) => request.get("/regional/restaurants", { params: { province } }),
};

export const assistantApi = {
  chat: (data) => request.post("/assistant/chat", data, { timeout: 30000 }),
  streamChat: (data, signal) => {
    const token = localStorage.getItem("mall_token");
    const headers = { "Content-Type": "application/json", Accept: "text/event-stream" };
    if (token) headers.Authorization = "Bearer " + token;
    return fetch("/api/assistant/chat/stream", {
      method: "POST",
      headers,
      body: JSON.stringify(data),
      signal,
    });
  },
};

export const cartApi = {
  list: () => request.get("/cart"),
  add: (data) => request.post("/cart", data),
  update: (id, data) => request.put("/cart/" + id, data),
  remove: (id) => request.delete("/cart/" + id),
  clear: () => request.delete("/cart"),
};

export const orderApi = {
  create: (data) => request.post("/orders", data),
  page: (params) => request.get("/orders", { params }),
  detail: (id) => request.get("/orders/" + id),
  pay: (id) => request.post("/orders/" + id + "/pay"),
  cancel: (id) => request.post("/orders/" + id + "/cancel"),
  confirm: (id) => request.post("/orders/" + id + "/confirm"),
  refund: (id) => request.post("/orders/" + id + "/refund"),
};

export const addressApi = {
  list: () => request.get("/address"),
  save: (data) => request.post("/address", data),
  update: (id, data) => request.put("/address/" + id, data),
  remove: (id) => request.delete("/address/" + id),
};

export const favoriteApi = {
  list: () => request.get("/favorites"),
  add: (productId) => request.post("/favorites/" + productId),
  remove: (productId) => request.delete("/favorites/" + productId),
};

export const reviewApi = {
  create: (data) => request.post("/reviews", data),
  my: (params) => request.get("/reviews/my", { params }),
};

export const merchantApi = {
  apply: (data) => request.post("/merchant/apply", data),
  shop: () => request.get("/merchant/shop"),
  updateShop: (data) => request.put("/merchant/shop", data),
  dashboard: () => request.get("/merchant/dashboard"),
  products: (params) => request.get("/merchant/products", { params }),
  createProduct: (data) => request.post("/merchant/products", data),
  updateProduct: (id, data) => request.put("/merchant/products/" + id, data),
  changeStatus: (id, status) => request.put("/merchant/products/" + id + "/status", { status }),
  removeProduct: (id) => request.delete("/merchant/products/" + id),
  categories: () => request.get("/merchant/categories"),
  orders: (params) => request.get("/merchant/orders", { params }),
  orderDetail: (id) => request.get("/merchant/orders/" + id),
  ship: (id, data) => request.post("/merchant/orders/" + id + "/ship", data),
  approveRefund: (id) => request.post("/merchant/orders/" + id + "/refund/approve"),
  rejectRefund: (id) => request.post("/merchant/orders/" + id + "/refund/reject"),
};

export const adminApi = {
  dashboard: () => request.get("/admin/dashboard"),
  shops: (params) => request.get("/admin/shops", { params }),
  auditShop: (id, data) => request.post("/admin/shops/" + id + "/audit", data),
  products: (params) => request.get("/admin/products", { params }),
  auditProduct: (id, data) => request.post("/admin/products/" + id + "/audit", data),
  users: (params) => request.get("/admin/users", { params }),
  userStatus: (id, status) => request.put("/admin/users/" + id + "/status", { status }),
  orders: (params) => request.get("/admin/orders", { params }),
  orderDetail: (id) => request.get("/admin/orders/" + id),
  categories: () => request.get("/admin/categories"),
  createCategory: (data) => request.post("/admin/categories", data),
  updateCategory: (id, data) => request.put("/admin/categories/" + id, data),
  removeCategory: (id) => request.delete("/admin/categories/" + id),
  banners: () => request.get("/admin/banners"),
  createBanner: (data) => request.post("/admin/banners", data),
  updateBanner: (id, data) => request.put("/admin/banners/" + id, data),
  removeBanner: (id) => request.delete("/admin/banners/" + id),
  audits: (params) => request.get("/admin/audits", { params }),
};
