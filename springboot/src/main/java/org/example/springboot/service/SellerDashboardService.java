package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.response.SellerStatisticsResponseDTO;
import org.example.springboot.entity.ShopOrder;
import org.example.springboot.entity.ShopProduct;
import org.example.springboot.mapper.ShopOrderMapper;
import org.example.springboot.mapper.ShopProductMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 商家数据统计服务（返回所有数据，不限制商家）
 *
 * @author system
 * @date 2025-01-27
 */
@Service
@Slf4j
public class SellerDashboardService {

    @Resource
    private ShopProductMapper shopProductMapper;

    @Resource
    private ShopOrderMapper shopOrderMapper;

    /**
     * 获取统计数据（所有订单和商品）
     */
    public SellerStatisticsResponseDTO getStatistics() {
        log.info("开始获取统计数据（全部数据）");

        SellerStatisticsResponseDTO statistics = SellerStatisticsResponseDTO.builder()
                .totalProducts(getTotalProducts())
                .onShelfProducts(getOnShelfProducts())
                .offShelfProducts(getOffShelfProducts())
                .totalOrders(getTotalOrders())
                .todayOrders(getTodayOrders())
                .totalSales(getTotalSales())
                .todaySales(getTodaySales())
                .pendingOrders(getPendingOrders())
                .paidOrders(getPaidOrders())
                .shippedOrders(getShippedOrders())
                .completedOrders(getCompletedOrders())
                .orderStatusDistribution(getOrderStatusDistribution())
                .last7DaysOrders(getLast7DaysOrders())
                .last7DaysSales(getLast7DaysSales())
                .build();

        log.info("统计数据获取完成");
        return statistics;
    }

    // ==================== 商品统计（全部商品）====================

    /**
     * 获取商品总数
     */
    private Long getTotalProducts() {
        return shopProductMapper.selectCount(null);
    }

    /**
     * 获取上架商品数
     */
    private Long getOnShelfProducts() {
        LambdaQueryWrapper<ShopProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopProduct::getStatus, 1);
        return shopProductMapper.selectCount(wrapper);
    }

    /**
     * 获取下架商品数
     */
    private Long getOffShelfProducts() {
        LambdaQueryWrapper<ShopProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopProduct::getStatus, 0);
        return shopProductMapper.selectCount(wrapper);
    }

    // ==================== 订单统计（全部订单）====================

    /**
     * 获取总订单数
     */
    private Long getTotalOrders() {
        return shopOrderMapper.selectCount(null);
    }

    /**
     * 获取今日订单数
     */
    private Long getTodayOrders() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(ShopOrder::getCreateTime, LocalDate.now().atStartOfDay());
        return shopOrderMapper.selectCount(wrapper);
    }

    /**
     * 获取总销售额（已支付、已发货、已完成的订单）
     */
    private BigDecimal getTotalSales() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        // 统计已支付(1)、已发货(2)、已完成(3)的订单
        wrapper.in(ShopOrder::getStatus, List.of(1, 2, 3));

        List<ShopOrder> orders = shopOrderMapper.selectList(wrapper);
        return orders.stream()
                .map(ShopOrder::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取今日销售额
     */
    private BigDecimal getTodaySales() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(ShopOrder::getCreateTime, LocalDate.now().atStartOfDay())
                .in(ShopOrder::getStatus, List.of(1, 2, 3));

        List<ShopOrder> orders = shopOrderMapper.selectList(wrapper);
        return orders.stream()
                .map(ShopOrder::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取待支付订单数（状态0）
     */
    private Long getPendingOrders() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrder::getStatus, 0);
        return shopOrderMapper.selectCount(wrapper);
    }

    /**
     * 获取已支付订单数（状态1）
     */
    private Long getPaidOrders() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrder::getStatus, 1);
        return shopOrderMapper.selectCount(wrapper);
    }

    /**
     * 获取已发货订单数（状态2）
     */
    private Long getShippedOrders() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrder::getStatus, 2);
        return shopOrderMapper.selectCount(wrapper);
    }

    /**
     * 获取已完成订单数（状态3）
     */
    private Long getCompletedOrders() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrder::getStatus, 3);
        return shopOrderMapper.selectCount(wrapper);
    }

    /**
     * 获取订单状态分布
     */
    private Map<String, Long> getOrderStatusDistribution() {
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("待支付", getPendingOrders());
        distribution.put("已支付", getPaidOrders());
        distribution.put("已发货", getShippedOrders());
        distribution.put("已完成", getCompletedOrders());
        distribution.put("已关闭", getClosedOrders());
        return distribution;
    }

    /**
     * 获取已关闭订单数（状态4）
     */
    private Long getClosedOrders() {
        LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopOrder::getStatus, 4);
        return shopOrderMapper.selectCount(wrapper);
    }

    /**
     * 获取近7天订单趋势
     */
    private List<SellerStatisticsResponseDTO.DailyStatistics> getLast7DaysOrders() {
        List<SellerStatisticsResponseDTO.DailyStatistics> statistics = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);

            LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(ShopOrder::getCreateTime, date.atStartOfDay())
                    .lt(ShopOrder::getCreateTime, date.plusDays(1).atStartOfDay());

            Long count = shopOrderMapper.selectCount(wrapper);

            statistics.add(SellerStatisticsResponseDTO.DailyStatistics.builder()
                    .date(dateStr)
                    .count(count)
                    .build());
        }

        return statistics;
    }

    /**
     * 获取近7天销售趋势
     */
    private List<SellerStatisticsResponseDTO.DailyStatistics> getLast7DaysSales() {
        List<SellerStatisticsResponseDTO.DailyStatistics> statistics = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);

            LambdaQueryWrapper<ShopOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(ShopOrder::getCreateTime, date.atStartOfDay())
                    .lt(ShopOrder::getCreateTime, date.plusDays(1).atStartOfDay())
                    .in(ShopOrder::getStatus, List.of(1, 2, 3));

            List<ShopOrder> orders = shopOrderMapper.selectList(wrapper);
            BigDecimal amount = orders.stream()
                    .map(ShopOrder::getPayAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            statistics.add(SellerStatisticsResponseDTO.DailyStatistics.builder()
                    .date(dateStr)
                    .amount(amount)
                    .count((long) orders.size())
                    .build());
        }

        return statistics;
    }
}