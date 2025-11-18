# 宜立方商城核心功能实现文档

## 1. 多端实时库存协同系统

### 1.1 功能概述
支持多仓库、多门店端库存实时同步，处理并发下单冲突，自动分配库存并锁定，超时未支付自动释放。

### 1.2 技术实现
- **分布式锁**：使用Redis实现分布式锁，防止并发下单冲突
- **数据库事务**：使用Spring事务管理库存的锁定、释放和确认操作
- **自动分配策略**：优先选择库存充足的仓库/门店
- **超时释放**：使用Redis的过期机制实现库存锁定超时自动释放

### 1.3 核心接口
```java
// 锁定库存
E3Result lockStock(Long itemId, Integer num, Long warehouseId, Long storeId);

// 释放库存
E3Result releaseStock(Long lockId);

// 确认库存
E3Result confirmStock(Long lockId);

// 获取库存数量
Integer getStockCount(Long itemId);

// 同步库存
E3Result syncStock(Long itemId, Long warehouseId, Long storeId, Integer stockNum);
```

### 1.4 数据库表
- `tb_stock`：多仓库/门店库存表
- `tb_warehouse`：仓库表
- `tb_store`：门店表
- `tb_stock_lock`：库存锁定表

## 2. 智能物流调度系统

### 2.1 功能概述
对接多物流商API，根据订单地址、重量等动态计算最优物流方案，生成电子面单并跟踪物流状态。

### 2.2 技术实现
- **费用计算**：根据物流模板的首重、首费、续重、续费计算总费用
- **最优选择**：选择费用最低的物流方案
- **API对接**：预留物流商API对接接口
- **状态跟踪**：实时查询和同步物流状态

### 2.3 核心接口
```java
// 计算最优物流方案
E3Result calculateBestLogistics(String orderId, String address, Double weight, Double volume);

// 生成电子面单
E3Result generateWaybill(Long logisticsId, String orderId, Map<String, String> params);

// 查询物流状态
E3Result queryLogisticsStatus(String logisticsCode, String waybillNumber);

// 同步物流状态
E3Result syncLogisticsStatus(String logisticsCode, String waybillNumber, String status, String description);

// 获取物流商列表
E3Result getLogisticsProviders();
```

### 2.4 数据库表
- `tb_logistics_provider`：物流商配置表
- `tb_logistics_template`：物流模板表

## 3. 会员行为分析与精准营销系统

### 3.1 功能概述
收集用户行为数据，构建用户画像，自动推送个性化优惠券、活动信息，支持A/B测试营销效果。

### 3.2 技术实现
- **行为收集**：记录用户浏览、收藏、下单等行为
- **用户画像**：分析用户行为和偏好，构建360度用户画像
- **个性化推荐**：基于用户画像推送优惠券和活动
- **A/B测试**：支持营销活动的A/B测试和效果分析

### 3.3 核心接口
```java
// 记录用户行为
E3Result recordUserBehavior(Long userId, String behaviorType, Long itemId, String orderId, String ip, String userAgent);

// 构建用户画像
E3Result buildUserProfile(Long userId);

// 推送个性化优惠券
E3Result pushPersonalizedCoupons(Long userId, Integer count);

// 推送个性化活动
E3Result pushPersonalizedActivities(Long userId);

// 创建A/B测试
E3Result createABTest(String testName, Map<String, Object> testGroups, Map<String, Object> testParams);

// 获取A/B测试结果
E3Result getABTestResult(Long testId);

// 分析用户行为趋势
E3Result analyzeUserBehaviorTrend(String startTime, String endTime, String behaviorType);
```

### 3.4 数据库表
- `tb_user_behavior`：用户行为表
- `tb_user_profile`：用户画像表
- `tb_coupon`：优惠券表
- `tb_user_coupon`：用户优惠券表

## 4. 系统集成说明

### 4.1 服务依赖
- 所有服务依赖于e3-common模块
- 使用Dubbo进行服务间通信
- 使用Redis作为分布式缓存
- 使用MySQL作为数据库

### 4.2 部署方式
- 每个服务模块独立打包部署
- 使用Zookeeper作为Dubbo注册中心
- 建议使用Nginx作为负载均衡

### 4.3 开发规范
- 遵循现有项目的代码风格和命名规范
- 所有接口返回E3Result格式
- 使用Spring的声明式事务管理
- 对外部API调用进行超时和异常处理
