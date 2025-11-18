package com.e3mall.stock.impl;

import com.e3mall.common.jedis.JedisClient;
import com.e3mall.common.pojo.E3Result;
import com.e3mall.common.utils.IDUtils;
import com.e3mall.stock.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 库存服务实现类
 */
@Transactional
public class StockServiceImpl implements StockService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JedisClient jedisClient;

    // 库存锁定超时时间（毫秒）
    private static final long LOCK_TIMEOUT = 30 * 60 * 1000;

    @Override
    public E3Result lockStock(Long itemId, Integer num, Long warehouseId, Long storeId) {
        // 1. 生成唯一锁定ID
        Long lockId = IDUtils.genItemId();
        
        // 2. 获取分布式锁，防止并发下单
        String lockKey = "stock_lock_" + itemId;
        String lockValue = jedisClient.set(lockKey, lockId.toString(), "NX", "PX", LOCK_TIMEOUT);
        
        if (lockValue == null || !"OK".equals(lockValue)) {
            // 获取锁失败，说明有其他线程正在处理
            return E3Result.build(500, "获取库存锁失败，请稍后重试");
        }
        
        try {
            // 3. 查询可用库存
            String sql = "SELECT stock_num - locked_num FROM tb_stock WHERE item_id = ? AND status = 1";
            if (warehouseId != null) {
                sql += " AND warehouse_id = ?";
            }
            if (storeId != null) {
                sql += " AND store_id = ?";
            }
            
            // 执行查询
            Integer availableStock;
            if (warehouseId != null && storeId != null) {
                availableStock = jdbcTemplate.queryForObject(sql, Integer.class, itemId, warehouseId, storeId);
            } else if (warehouseId != null) {
                availableStock = jdbcTemplate.queryForObject(sql, Integer.class, itemId, warehouseId);
            } else if (storeId != null) {
                availableStock = jdbcTemplate.queryForObject(sql, Integer.class, itemId, storeId);
            } else {
                // 自动分配仓库/门店，优先选择库存充足的
                sql = "SELECT stock_num - locked_num FROM tb_stock WHERE item_id = ? AND status = 1 AND stock_num - locked_num >= ? ORDER BY stock_num - locked_num DESC LIMIT 1";
                availableStock = jdbcTemplate.queryForObject(sql, Integer.class, itemId, num);
            }
            
            if (availableStock == null || availableStock < num) {
                return E3Result.build(500, "库存不足");
            }
            
            // 4. 锁定库存
            String updateSql = "UPDATE tb_stock SET locked_num = locked_num + ?, updated = ? WHERE item_id = ?";
            // 这里需要根据实际情况完善更新条件
            int rows = jdbcTemplate.update(updateSql, num, new Date(), itemId);
            
            if (rows <= 0) {
                return E3Result.build(500, "库存锁定失败");
            }
            
            // 5. 记录库存锁定信息到数据库
            String insertLockSql = "INSERT INTO tb_stock_lock (lock_id, item_id, num, warehouse_id, store_id, status, created) VALUES (?, ?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(insertLockSql, lockId, itemId, num, warehouseId, storeId, 1, new Date());
            
            // 6. 设置锁的过期时间
            jedisClient.expire(lockKey, (int)(LOCK_TIMEOUT / 1000));
            
            return E3Result.ok(lockId);
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "库存锁定失败：" + e.getMessage());
        } finally {
            // 释放分布式锁
            String currentLockValue = jedisClient.get(lockKey);
            if (currentLockValue != null && lockId.toString().equals(currentLockValue)) {
                jedisClient.del(lockKey);
            }
        }
    }

    @Override
    public E3Result releaseStock(Long lockId) {
        try {
            // 1. 查询锁定信息
            String sql = "SELECT item_id, num, warehouse_id, store_id FROM tb_stock_lock WHERE lock_id = ? AND status = 1";
            // 这里需要根据实际情况处理查询结果
            
            // 2. 释放库存
            String updateSql = "UPDATE tb_stock SET locked_num = locked_num - ?, updated = ? WHERE item_id = ?";
            // 完善更新条件
            int rows = jdbcTemplate.update(updateSql, 0, new Date(), 0L); // 占位符
            
            if (rows <= 0) {
                return E3Result.build(500, "库存释放失败");
            }
            
            // 3. 更新锁定状态
            String updateLockSql = "UPDATE tb_stock_lock SET status = 2, updated = ? WHERE lock_id = ?";
            jdbcTemplate.update(updateLockSql, new Date(), lockId);
            
            return E3Result.ok();
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "库存释放失败：" + e.getMessage());
        }
    }

    @Override
    public E3Result confirmStock(Long lockId) {
        try {
            // 1. 查询锁定信息
            String sql = "SELECT item_id, num, warehouse_id, store_id FROM tb_stock_lock WHERE lock_id = ? AND status = 1";
            // 处理查询结果
            
            // 2. 扣减实际库存
            String updateSql = "UPDATE tb_stock SET stock_num = stock_num - ?, locked_num = locked_num - ?, updated = ? WHERE item_id = ?";
            // 完善更新条件
            int rows = jdbcTemplate.update(updateSql, 0, 0, new Date(), 0L); // 占位符
            
            if (rows <= 0) {
                return E3Result.build(500, "库存确认失败");
            }
            
            // 3. 更新锁定状态
            String updateLockSql = "UPDATE tb_stock_lock SET status = 3, updated = ? WHERE lock_id = ?";
            jdbcTemplate.update(updateLockSql, new Date(), lockId);
            
            return E3Result.ok();
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "库存确认失败：" + e.getMessage());
        }
    }

    @Override
    public Integer getStockCount(Long itemId) {
        String sql = "SELECT SUM(stock_num - locked_num) FROM tb_stock WHERE item_id = ? AND status = 1";
        return jdbcTemplate.queryForObject(sql, Integer.class, itemId);
    }

    @Override
    public E3Result syncStock(Long itemId, Long warehouseId, Long storeId, Integer stockNum) {
        try {
            String sql = "INSERT INTO tb_stock (item_id, warehouse_id, store_id, stock_num, locked_num, status, created, updated) " +
                    "VALUES (?, ?, ?, ?, 0, 1, ?, ?) ON DUPLICATE KEY UPDATE stock_num = ?, updated = ?";
            
            Date now = new Date();
            jdbcTemplate.update(sql, itemId, warehouseId, storeId, stockNum, now, now, stockNum, now);
            
            return E3Result.ok();
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "库存同步失败：" + e.getMessage());
        }
    }
}
