import { defineStore } from "pinia";
import { cartApi } from "../api";

export const useCartStore = defineStore("cart", {
  state: () => ({
    items: [],
  }),
  getters: {
    count: (state) => state.items.reduce((sum, item) => sum + item.quantity, 0),
    checkedItems: (state) => state.items.filter((item) => item.checked === 1),
    checkedTotal() {
      return this.checkedItems.reduce((sum, item) => sum + Number(item.subtotal || 0), 0);
    },
  },
  actions: {
    async load() {
      const res = await cartApi.list();
      this.items = res.data || [];
    },
    clearLocal() {
      this.items = [];
    },
  },
});
