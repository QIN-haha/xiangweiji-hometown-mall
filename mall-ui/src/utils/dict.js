export const orderStatusMap = {
  0: { label: "待付款", type: "warning" },
  1: { label: "待发货", type: "primary" },
  2: { label: "待收货", type: "success" },
  3: { label: "已完成", type: "info" },
  4: { label: "已取消", type: "info" },
  5: { label: "退款中", type: "danger" },
  6: { label: "已退款", type: "info" },
};

export const productStatusMap = {
  0: { label: "待审核", type: "warning" },
  1: { label: "在售", type: "success" },
  2: { label: "已下架", type: "info" },
  3: { label: "已驳回", type: "danger" },
};

export const shopStatusMap = {
  0: { label: "待审核", type: "warning" },
  1: { label: "正常营业", type: "success" },
  2: { label: "已驳回", type: "danger" },
  3: { label: "已停用", type: "info" },
};

export const roleMap = {
  BUYER: { label: "买家", type: "info" },
  MERCHANT: { label: "商家", type: "success" },
  ADMIN: { label: "管理员", type: "danger" },
};

export function orderStatus(status) {
  return orderStatusMap[status] || { label: "未知状态", type: "info" };
}

export function productStatus(status) {
  return productStatusMap[status] || { label: "未知状态", type: "info" };
}

export function shopStatus(status) {
  return shopStatusMap[status] || { label: "未知状态", type: "info" };
}

export function roleInfo(role) {
  return roleMap[role] || { label: role || "访客", type: "info" };
}
