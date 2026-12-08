const LOCAL_PRODUCT_IMAGE = /^\/images\/products\/([^/?#]+)\.(?:jpe?g|png)$/i;

/**
 * 本地商品图优先使用同名的 WebP 版本（构建时已压缩），其余图片保持原地址。
 */
export function webpImage(path) {
  if (!path) return path;
  return path.replace(LOCAL_PRODUCT_IMAGE, "/images/products/$1.webp");
}
