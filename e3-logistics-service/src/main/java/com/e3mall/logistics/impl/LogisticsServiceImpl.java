package com.e3mall.logistics.impl;

import com.e3mall.common.pojo.E3Result;
import com.e3mall.logistics.LogisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 物流服务实现类
 */
public class LogisticsServiceImpl implements LogisticsService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public E3Result calculateBestLogistics(String orderId, String address, Double weight, Double volume) {
        try {
            // 1. 查询所有可用的物流商和模板
            String sql = "SELECT lp.id as provider_id, lp.name as provider_name, lp.code as provider_code, " +
                    "lt.id as template_id, lt.start_weight, lt.start_fee, lt.add_weight, lt.add_fee " +
                    "FROM tb_logistics_provider lp " +
                    "JOIN tb_logistics_template lt ON lp.id = lt.provider_id " +
                    "WHERE lp.status = 1 AND lt.status = 1";
            
            List<Map<String, Object>> logisticsList = jdbcTemplate.queryForList(sql);
            
            if (logisticsList.isEmpty()) {
                return E3Result.build(500, "没有可用的物流商");
            }
            
            // 2. 计算每个物流商的费用
            List<Map<String, Object>> costList = new ArrayList<>();
            
            for (Map<String, Object> logistics : logisticsList) {
                Double startWeight = (Double) logistics.get("start_weight");
                Double startFee = (Double) logistics.get("start_fee");
                Double addWeight = (Double) logistics.get("add_weight");
                Double addFee = (Double) logistics.get("add_fee");
                
                Double totalCost;
                if (weight <= startWeight) {
                    totalCost = startFee;
                } else {
                    double extraWeight = weight - startWeight;
                    int extraUnits = (int) Math.ceil(extraWeight / addWeight);
                    totalCost = startFee + (extraUnits * addFee);
                }
                
                Map<String, Object> costInfo = new HashMap<>(logistics);
                costInfo.put("total_cost", totalCost);
                costList.add(costInfo);
            }
            
            // 3. 选择最优物流方案（这里简单选择费用最低的）
            Map<String, Object> bestLogistics = null;
            Double minCost = Double.MAX_VALUE;
            
            for (Map<String, Object> costInfo : costList) {
                Double totalCost = (Double) costInfo.get("total_cost");
                if (totalCost < minCost) {
                    minCost = totalCost;
                    bestLogistics = costInfo;
                }
            }
            
            return E3Result.ok(bestLogistics);
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "计算物流方案失败：" + e.getMessage());
        }
    }

    @Override
    public E3Result generateWaybill(Long logisticsId, String orderId, Map<String, String> params) {
        try {
            // 1. 查询物流商信息
            String sql = "SELECT code FROM tb_logistics_provider WHERE id = ? AND status = 1";
            String logisticsCode = jdbcTemplate.queryForObject(sql, String.class, logisticsId);
            
            // 2. 生成运单号（这里使用简单的生成规则）
            String waybillNumber = logisticsCode + System.currentTimeMillis();
            
            // 3. 保存电子面单信息到数据库（需要创建相应的表）
            // 省略保存逻辑
            
            // 4. 调用物流商API生成电子面单
            // 这里需要根据实际物流商API进行实现
            
            Map<String, Object> waybillInfo = new HashMap<>();
            waybillInfo.put("logistics_code", logisticsCode);
            waybillInfo.put("waybill_number", waybillNumber);
            waybillInfo.put("order_id", orderId);
            waybillInfo.put("status", "generated");
            
            return E3Result.ok(waybillInfo);
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "生成电子面单失败：" + e.getMessage());
        }
    }

    @Override
    public E3Result queryLogisticsStatus(String logisticsCode, String waybillNumber) {
        try {
            // 调用物流商API查询物流状态
            // 这里需要根据实际物流商API进行实现
            
            Map<String, Object> statusInfo = new HashMap<>();
            statusInfo.put("logistics_code", logisticsCode);
            statusInfo.put("waybill_number", waybillNumber);
            statusInfo.put("current_status", "在途");
            statusInfo.put("description", "快递正在运输中");
            statusInfo.put("update_time", "2023-01-01 10:00:00");
            
            return E3Result.ok(statusInfo);
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "查询物流状态失败：" + e.getMessage());
        }
    }

    @Override
    public E3Result syncLogisticsStatus(String logisticsCode, String waybillNumber, String status, String description) {
        try {
            // 1. 更新本地物流状态
            String sql = "UPDATE tb_order SET shipping_status = ?, shipping_description = ?, shipping_update_time = NOW() " +
                    "WHERE order_id = (SELECT order_id FROM tb_waybill WHERE waybill_number = ?)";
            // 执行更新
            
            // 2. 记录物流状态日志
            String logSql = "INSERT INTO tb_logistics_status_log (logistics_code, waybill_number, status, description, created) " +
                    "VALUES (?, ?, ?, ?, NOW())";
            jdbcTemplate.update(logSql, logisticsCode, waybillNumber, status, description);
            
            return E3Result.ok();
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "同步物流状态失败：" + e.getMessage());
        }
    }

    @Override
    public E3Result getLogisticsProviders() {
        try {
            String sql = "SELECT id, name, code, status FROM tb_logistics_provider WHERE status = 1";
            List<Map<String, Object>> providers = jdbcTemplate.queryForList(sql);
            
            return E3Result.ok(providers);
            
        } catch (Exception e) {
            e.printStackTrace();
            return E3Result.build(500, "获取物流商列表失败：" + e.getMessage());
        }
    }
}
