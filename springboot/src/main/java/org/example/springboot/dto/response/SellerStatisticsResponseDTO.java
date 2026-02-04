package org.example.springboot.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商家统计数据响应DTO
 * 
 * @author system
 * @date 2025-01-27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商家统计数据响应")
public class SellerStatisticsResponseDTO {

    @Schema(description = "商品总数")
    private Long totalProducts;

    @Schema(description = "上架商品数")
    private Long onShelfProducts;

    @Schema(description = "下架商品数")
    private Long offShelfProducts;

    @Schema(description = "总订单数")
    private Long totalOrders;

    @Schema(description = "今日订单数")
    private Long todayOrders;

    @Schema(description = "总销售额")
    private BigDecimal totalSales;

    @Schema(description = "今日销售额")
    private BigDecimal todaySales;

    @Schema(description = "待支付订单数")
    private Long pendingOrders;

    @Schema(description = "已支付订单数")
    private Long paidOrders;

    @Schema(description = "已发货订单数")
    private Long shippedOrders;

    @Schema(description = "已完成订单数")
    private Long completedOrders;

    @Schema(description = "订单状态分布")
    private Map<String, Long> orderStatusDistribution;

    @Schema(description = "近7天订单趋势")
    private List<DailyStatistics> last7DaysOrders;

    @Schema(description = "近7天销售趋势")
    private List<DailyStatistics> last7DaysSales;

    /**
     * 每日统计数据
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "每日统计数据")
    public static class DailyStatistics {
        @Schema(description = "日期")
        private String date;

        @Schema(description = "数值")
        private Long count;

        @Schema(description = "金额")
        private BigDecimal amount;
    }
}
