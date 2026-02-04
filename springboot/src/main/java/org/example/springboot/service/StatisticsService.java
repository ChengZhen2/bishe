package org.example.springboot.service;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.mapper.StatisticsMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 数据统计业务逻辑层
 * 包含定时任务和统计查询
 * 
 * @author system
 * @date 2025-01-27
 */
@Slf4j
@Service
public class StatisticsService {

    @Resource
    private StatisticsMapper statisticsMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "statistics:";
    private static final int CACHE_EXPIRE_HOURS = 24;

    /**
     * 用户增长统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 用户增长统计数据
     */
    public List<Map<String, Object>> getUserGrowthStatistics(String startDate, String endDate) {
        log.info("查询用户增长统计: startDate={}, endDate={}", startDate, endDate);
        
        String cacheKey = CACHE_PREFIX + "user_growth:" + startDate + ":" + endDate;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取用户增长统计");
            return cached;
        }
        
        List<Map<String, Object>> statistics = statisticsMapper.selectUserGrowthStatistics(startDate, endDate);
        redisTemplate.opsForValue().set(cacheKey, statistics, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return statistics;
    }

    /**
     * 用户角色分布统计
     * 
     * @return 角色分布数据
     */
    public List<Map<String, Object>> getUserRoleDistribution() {
        log.info("查询用户角色分布统计");
        
        String cacheKey = CACHE_PREFIX + "user_role_distribution";
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取用户角色分布统计");
            return cached;
        }
        
        List<Map<String, Object>> distribution = statisticsMapper.selectUserRoleDistribution();
        redisTemplate.opsForValue().set(cacheKey, distribution, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return distribution;
    }

    /**
     * 活跃用户统计
     * 
     * @param days 最近N天
     * @return 活跃用户数
     */
    public Long countActiveUsers(Integer days) {
        log.info("查询活跃用户统计: days={}", days);
        
        String cacheKey = CACHE_PREFIX + "active_users:" + days;
        Long cached = (Long) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取活跃用户统计");
            return cached;
        }
        
        Long count = statisticsMapper.countActiveUsers(days);
        redisTemplate.opsForValue().set(cacheKey, count, 1, TimeUnit.HOURS);
        
        return count;
    }

    /**
     * 订单统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param status 订单状态（可选）
     * @return 订单统计数据
     */
    public List<Map<String, Object>> getOrderStatistics(String startDate, String endDate, Integer status) {
        log.info("查询订单统计: startDate={}, endDate={}, status={}", startDate, endDate, status);
        
        String cacheKey = CACHE_PREFIX + "order:" + startDate + ":" + endDate + ":" + status;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取订单统计");
            return cached;
        }
        
        List<Map<String, Object>> statistics = statisticsMapper.selectOrderStatistics(startDate, endDate, status);
        redisTemplate.opsForValue().set(cacheKey, statistics, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return statistics;
    }

    /**
     * 销售额统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 销售额统计数据
     */
    public List<Map<String, Object>> getSalesStatistics(String startDate, String endDate) {
        log.info("查询销售额统计: startDate={}, endDate={}", startDate, endDate);
        
        String cacheKey = CACHE_PREFIX + "sales:" + startDate + ":" + endDate;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取销售额统计");
            return cached;
        }
        
        List<Map<String, Object>> statistics = statisticsMapper.selectSalesStatistics(startDate, endDate);
        redisTemplate.opsForValue().set(cacheKey, statistics, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return statistics;
    }

    /**
     * 退款率统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 退款率
     */
    public Double getRefundRate(String startDate, String endDate) {
        log.info("查询退款率统计: startDate={}, endDate={}", startDate, endDate);
        
        Double rate = statisticsMapper.calculateRefundRate(startDate, endDate);
        return rate != null ? rate : 0.0;
    }

    /**
     * 商品销量TOP10
     * 
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 销量TOP10商品
     */
    public List<Map<String, Object>> getTop10ProductsBySales(String startDate, String endDate) {
        log.info("查询商品销量TOP10: startDate={}, endDate={}", startDate, endDate);
        
        String cacheKey = CACHE_PREFIX + "top10_products:" + startDate + ":" + endDate;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取商品销量TOP10");
            return cached;
        }
        
        List<Map<String, Object>> topProducts = statisticsMapper.selectTop10ProductsBySales(startDate, endDate);
        redisTemplate.opsForValue().set(cacheKey, topProducts, 1, TimeUnit.HOURS);
        
        return topProducts;
    }

    /**
     * 商品浏览统计
     * 
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 商品浏览统计数据
     */
    public List<Map<String, Object>> getProductViewStatistics(String startDate, String endDate) {
        log.info("查询商品浏览统计: startDate={}, endDate={}", startDate, endDate);
        
        // TODO: 需要商品浏览记录表支持
        return List.of();
    }

    /**
     * 平台访问量统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 访问量统计数据
     */
    public List<Map<String, Object>> getPlatformVisitStatistics(String startDate, String endDate) {
        log.info("查询平台访问量统计: startDate={}, endDate={}", startDate, endDate);
        
        // TODO: 需要访问日志表支持
        return List.of();
    }

    /**
     * 转化率统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 转化率
     */
    public Double getConversionRate(String startDate, String endDate) {
        log.info("查询转化率统计: startDate={}, endDate={}", startDate, endDate);
        
        Double rate = statisticsMapper.calculateConversionRate(startDate, endDate);
        return rate != null ? rate : 0.0;
    }

    /**
     * 用户留存率统计
     * 
     * @param days 留存天数
     * @return 留存率
     */
    public Double getRetentionRate(Integer days) {
        log.info("查询用户留存率统计: days={}", days);
        
        Double rate = statisticsMapper.calculateRetentionRate(days);
        return rate != null ? rate : 0.0;
    }

    // ========== 定时任务 ==========

    /**
     * 每日统计任务
     * 每天凌晨2点执行，统计昨日数据
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Async
    public void dailyStatistics() {
        try {
            log.info("开始执行每日统计任务");
            
            LocalDate yesterday = LocalDate.now().minusDays(1);
            String dateStr = yesterday.format(DateTimeFormatter.ISO_DATE);
            
            // 统计昨日新增用户
            List<Map<String, Object>> userGrowth = getUserGrowthStatistics(dateStr, dateStr);
            log.info("昨日新增用户统计完成: {}", userGrowth);
            
            // 统计昨日订单
            List<Map<String, Object>> orderStats = getOrderStatistics(dateStr, dateStr, null);
            log.info("昨日订单统计完成: {}", orderStats);
            
            // 统计昨日销售额
            List<Map<String, Object>> salesStats = getSalesStatistics(dateStr, dateStr);
            log.info("昨日销售额统计完成: {}", salesStats);
            
            // 清除相关缓存，确保数据最新
            clearDailyCache(dateStr);
            
            log.info("每日统计任务完成");
            
        } catch (Exception e) {
            log.error("每日统计任务执行失败", e);
        }
    }

    /**
     * 每周统计任务
     * 每周一执行，统计上周数据
     */
    @Scheduled(cron = "0 0 0 * * MON")
    @Async
    public void weeklyStatistics() {
        try {
            log.info("开始执行每周统计任务");
            
            LocalDate today = LocalDate.now();
            LocalDate lastWeekStart = today.minusWeeks(1).minusDays(today.getDayOfWeek().getValue() - 1);
            LocalDate lastWeekEnd = lastWeekStart.plusDays(6);
            
            String startDate = lastWeekStart.format(DateTimeFormatter.ISO_DATE);
            String endDate = lastWeekEnd.format(DateTimeFormatter.ISO_DATE);
            
            // 统计上周用户增长
            List<Map<String, Object>> userGrowth = getUserGrowthStatistics(startDate, endDate);
            log.info("上周用户增长统计完成: {}", userGrowth);
            
            // 统计上周订单
            List<Map<String, Object>> orderStats = getOrderStatistics(startDate, endDate, null);
            log.info("上周订单统计完成: {}", orderStats);
            
            // 统计上周销售额
            List<Map<String, Object>> salesStats = getSalesStatistics(startDate, endDate);
            log.info("上周销售额统计完成: {}", salesStats);
            
            // 统计上周退款率
            Double refundRate = getRefundRate(startDate, endDate);
            log.info("上周退款率统计完成: {}", refundRate);
            
            // 统计上周转化率
            Double conversionRate = getConversionRate(startDate, endDate);
            log.info("上周转化率统计完成: {}", conversionRate);
            
            // 清除相关缓存
            clearWeeklyCache(startDate, endDate);
            
            log.info("每周统计任务完成");
            
        } catch (Exception e) {
            log.error("每周统计任务执行失败", e);
        }
    }

    /**
     * 清除每日统计缓存
     */
    private void clearDailyCache(String date) {
        try {
            redisTemplate.delete(CACHE_PREFIX + "user_growth:" + date + ":" + date);
            redisTemplate.delete(CACHE_PREFIX + "order:" + date + ":" + date + ":null");
            redisTemplate.delete(CACHE_PREFIX + "sales:" + date + ":" + date);
            log.debug("清除每日统计缓存完成: date={}", date);
        } catch (Exception e) {
            log.warn("清除每日统计缓存失败", e);
        }
    }

    /**
     * 清除每周统计缓存
     */
    private void clearWeeklyCache(String startDate, String endDate) {
        try {
            redisTemplate.delete(CACHE_PREFIX + "user_growth:" + startDate + ":" + endDate);
            redisTemplate.delete(CACHE_PREFIX + "order:" + startDate + ":" + endDate + ":null");
            redisTemplate.delete(CACHE_PREFIX + "sales:" + startDate + ":" + endDate);
            log.debug("清除每周统计缓存完成: startDate={}, endDate={}", startDate, endDate);
        } catch (Exception e) {
            log.warn("清除每周统计缓存失败", e);
        }
    }
}
