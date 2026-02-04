package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 数据统计数据访问层
 * 复杂统计查询
 * 
 * @author system
 * @date 2025-01-27
 */
@Mapper
public interface StatisticsMapper {

    /**
     * 用户增长统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 每日用户增长数据
     */
    List<Map<String, Object>> selectUserGrowthStatistics(@Param("startDate") String startDate,
                                                         @Param("endDate") String endDate);

    /**
     * 用户角色分布统计
     * 
     * @return 角色分布数据
     */
    List<Map<String, Object>> selectUserRoleDistribution();

    /**
     * 活跃用户统计
     * 
     * @param days 最近N天
     * @return 活跃用户数
     */
    Long countActiveUsers(@Param("days") Integer days);

    /**
     * 订单统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param status 订单状态（可选）
     * @return 订单统计数据
     */
    List<Map<String, Object>> selectOrderStatistics(@Param("startDate") String startDate,
                                                    @Param("endDate") String endDate,
                                                    @Param("status") Integer status);

    /**
     * 销售额统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 销售额统计数据
     */
    List<Map<String, Object>> selectSalesStatistics(@Param("startDate") String startDate,
                                                    @Param("endDate") String endDate);

    /**
     * 退款率统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 退款率
     */
    Double calculateRefundRate(@Param("startDate") String startDate,
                              @Param("endDate") String endDate);

    /**
     * 商品销量TOP10
     * 
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 销量TOP10商品
     */
    List<Map<String, Object>> selectTop10ProductsBySales(@Param("startDate") String startDate,
                                                         @Param("endDate") String endDate);

    /**
     * 商品浏览统计
     * 
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 商品浏览统计数据
     */
    List<Map<String, Object>> selectProductViewStatistics(@Param("startDate") String startDate,
                                                          @Param("endDate") String endDate);

    /**
     * 平台访问量统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 访问量统计数据
     */
    List<Map<String, Object>> selectPlatformVisitStatistics(@Param("startDate") String startDate,
                                                             @Param("endDate") String endDate);

    /**
     * 转化率统计
     * 
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 转化率
     */
    Double calculateConversionRate(@Param("startDate") String startDate,
                                  @Param("endDate") String endDate);

    /**
     * 用户留存率统计
     * 
     * @param days 留存天数
     * @return 留存率
     */
    Double calculateRetentionRate(@Param("days") Integer days);
}
