package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.springboot.entity.ShopProduct;

import java.util.List;
import java.util.Map;

/**
 * 商品审核数据访问层
 * 
 * @author system
 * @date 2025-01-27
 */
@Mapper
public interface ProductReviewMapper extends BaseMapper<ShopProduct> {

    /**
     * 查询待审核商品列表
     * 
     * @param status 商品状态（0下架/待审核）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 待审核商品列表
     */
    List<Map<String, Object>> selectPendingReviewProducts(@Param("status") Integer status,
                                                          @Param("startDate") String startDate,
                                                          @Param("endDate") String endDate);

    /**
     * 统计待审核商品数量
     * 
     * @return 待审核商品数量
     */
    Long countPendingReviewProducts();

    /**
     * 查询审核历史记录
     * 
     * 注意：需要审核日志表支持，当前为占位方法
     * 
     * @param productId 商品ID（可选）
     * @param reviewerId 审核人ID（可选）
     * @param reviewResult 审核结果（可选）
     * @return 审核历史记录
     */
    List<Map<String, Object>> selectReviewHistory(@Param("productId") String productId,
                                                  @Param("reviewerId") Long reviewerId,
                                                  @Param("reviewResult") Integer reviewResult);

    /**
     * 统计审核通过率
     * 
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 审核通过率
     */
    Double calculateApprovalRate(@Param("startDate") String startDate,
                                 @Param("endDate") String endDate);
}
