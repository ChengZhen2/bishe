package org.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.springboot.entity.User;

import java.util.List;
import java.util.Map;

/**
 * 商家数据访问层
 * 扩展用户查询，关联店铺信息
 * 
 * @author system
 * @date 2025-01-27
 */
@Mapper
public interface SellerMapper extends BaseMapper<User> {

    /**
     * 查询商家列表（关联店铺信息）
     * 
     * @param sellerId 商家ID（可选）
     * @return 商家列表，包含店铺信息
     */
    List<Map<String, Object>> selectSellerList(@Param("sellerId") Long sellerId);

    /**
     * 统计商家商品数量
     * 
     * @param sellerId 商家ID
     * @return 商品数量
     */
    Long countProductsBySeller(@Param("sellerId") Long sellerId);

    /**
     * 统计商家订单数量
     * 
     * @param sellerId 商家ID
     * @param status 订单状态（可选）
     * @return 订单数量
     */
    Long countOrdersBySeller(@Param("sellerId") Long sellerId, @Param("status") Integer status);

    /**
     * 统计商家销售额
     * 
     * @param sellerId 商家ID
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 销售额
     */
    Double sumSalesBySeller(@Param("sellerId") Long sellerId, 
                           @Param("startDate") String startDate, 
                           @Param("endDate") String endDate);

    /**
     * 查询商家统计信息
     * 
     * @param sellerId 商家ID
     * @return 统计信息Map
     */
    Map<String, Object> selectSellerStatistics(@Param("sellerId") Long sellerId);
}
