package com.e3mall.marketing;

import com.e3mall.common.pojo.E3Result;

import java.util.Map;

/**
 * 营销服务接口
 */
public interface MarketingService {

    /**
     * 记录用户行为
     * @param userId 用户ID
     * @param behaviorType 行为类型
     * @param itemId 商品ID
     * @param orderId 订单ID
     * @param ip IP地址
     * @param userAgent 用户代理
     * @return 记录结果
     */
    E3Result recordUserBehavior(Long userId, String behaviorType, Long itemId, String orderId, String ip, String userAgent);

    /**
     * 构建用户画像
     * @param userId 用户ID
     * @return 用户画像
     */
    E3Result buildUserProfile(Long userId);

    /**
     * 推送个性化优惠券
     * @param userId 用户ID
     * @param count 推送数量
     * @return 推送结果
     */
    E3Result pushPersonalizedCoupons(Long userId, Integer count);

    /**
     * 推送个性化活动
     * @param userId 用户ID
     * @return 推送结果
     */
    E3Result pushPersonalizedActivities(Long userId);

    /**
     * 创建A/B测试
     * @param testName 测试名称
     * @param testGroups 测试分组
     * @param testParams 测试参数
     * @return 测试ID
     */
    E3Result createABTest(String testName, Map<String, Object> testGroups, Map<String, Object> testParams);

    /**
     * 获取A/B测试结果
     * @param testId 测试ID
     * @return 测试结果
     */
    E3Result getABTestResult(Long testId);

    /**
     * 分析用户行为趋势
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param behaviorType 行为类型
     * @return 分析结果
     */
    E3Result analyzeUserBehaviorTrend(String startTime, String endTime, String behaviorType);
}
