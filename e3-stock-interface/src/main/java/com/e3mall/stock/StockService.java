package com.e3mall.stock;

import com.e3mall.common.pojo.E3Result;

/**
 * 库存服务接口
 */
public interface StockService {

    /**
     * 锁定库存
     * @param itemId 商品ID
     * @param num 数量
     * @param warehouseId 仓库ID（可为空，自动分配）
     * @param storeId 门店ID（可为空，表示仓库）
     * @return 锁定结果，包含锁定ID
     */
    E3Result lockStock(Long itemId, Integer num, Long warehouseId, Long storeId);

    /**
     * 释放库存
     * @param lockId 锁定ID
     * @return 释放结果
     */
    E3Result releaseStock(Long lockId);

    /**
     * 确认库存（订单支付成功后）
     * @param lockId 锁定ID
     * @return 确认结果
     */
    E3Result confirmStock(Long lockId);

    /**
     * 获取商品库存信息
     * @param itemId 商品ID
     * @return 库存信息
     */
    Integer getStockCount(Long itemId);

    /**
     * 同步库存（多端同步）
     * @param itemId 商品ID
     * @param warehouseId 仓库ID
     * @param storeId 门店ID
     * @param stockNum 库存数量
     * @return 同步结果
     */
    E3Result syncStock(Long itemId, Long warehouseId, Long storeId, Integer stockNum);
}
