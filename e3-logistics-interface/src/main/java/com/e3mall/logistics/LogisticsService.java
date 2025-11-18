package com.e3mall.logistics;

import com.e3mall.common.pojo.E3Result;

import java.util.Map;

/**
 * 物流服务接口
 */
public interface LogisticsService {

    /**
     * 计算最优物流方案
     * @param orderId 订单ID
     * @param address 收货地址
     * @param weight 重量(kg)
     * @param volume 体积(m³)
     * @return 最优物流方案
     */
    E3Result calculateBestLogistics(String orderId, String address, Double weight, Double volume);

    /**
     * 生成电子面单
     * @param logisticsId 物流方案ID
     * @param orderId 订单ID
     * @param params 额外参数
     * @return 电子面单信息
     */
    E3Result generateWaybill(Long logisticsId, String orderId, Map<String, String> params);

    /**
     * 查询物流状态
     * @param logisticsCode 物流商编码
     * @param waybillNumber 运单号
     * @return 物流状态信息
     */
    E3Result queryLogisticsStatus(String logisticsCode, String waybillNumber);

    /**
     * 同步物流状态
     * @param logisticsCode 物流商编码
     * @param waybillNumber 运单号
     * @param status 物流状态
     * @param description 状态描述
     * @return 同步结果
     */
    E3Result syncLogisticsStatus(String logisticsCode, String waybillNumber, String status, String description);

    /**
     * 获取物流商列表
     * @return 物流商列表
     */
    E3Result getLogisticsProviders();
}
