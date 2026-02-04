package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.User;
import org.example.springboot.enums.UserType;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.SellerMapper;
import org.example.springboot.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 商家业务逻辑层
 * 
 * @author system
 * @date 2025-01-27
 */
@Slf4j
@Service
public class SellerService {

    @Resource
    private SellerMapper sellerMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 获取商家信息（关联店铺信息）
     * 
     * @param sellerId 商家ID
     * @return 商家信息（包含店铺信息）
     */
    public Map<String, Object> getSellerInfo(Long sellerId) {
        log.info("获取商家信息: sellerId={}", sellerId);
        
        // 验证用户是否为商家
        User user = userMapper.selectById(sellerId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!UserType.SELLER.getCode().equals(user.getUserType())) {
            throw new BusinessException("该用户不是商家");
        }
        
        List<Map<String, Object>> sellerList = sellerMapper.selectSellerList(sellerId);
        if (sellerList == null || sellerList.isEmpty()) {
            throw new BusinessException("商家信息不存在");
        }
        
        return sellerList.get(0);
    }

    /**
     * 获取商家统计信息
     * 
     * @param sellerId 商家ID
     * @return 统计信息
     */
    public Map<String, Object> getSellerStatistics(Long sellerId) {
        log.info("获取商家统计信息: sellerId={}", sellerId);
        
        Map<String, Object> statistics = sellerMapper.selectSellerStatistics(sellerId);
        if (statistics == null) {
            throw new BusinessException("商家统计信息不存在");
        }
        
        return statistics;
    }

    /**
     * 统计商家商品数量
     * 
     * @param sellerId 商家ID
     * @return 商品数量
     */
    public Long countSellerProducts(Long sellerId) {
        log.debug("统计商家商品数量: sellerId={}", sellerId);
        return sellerMapper.countProductsBySeller(sellerId);
    }

    /**
     * 统计商家订单数量
     * 
     * @param sellerId 商家ID
     * @param status 订单状态（可选）
     * @return 订单数量
     */
    public Long countSellerOrders(Long sellerId, Integer status) {
        log.debug("统计商家订单数量: sellerId={}, status={}", sellerId, status);
        return sellerMapper.countOrdersBySeller(sellerId, status);
    }

    /**
     * 统计商家销售额
     * 
     * @param sellerId 商家ID
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 销售额
     */
    public Double sumSellerSales(Long sellerId, String startDate, String endDate) {
        log.debug("统计商家销售额: sellerId={}, startDate={}, endDate={}", sellerId, startDate, endDate);
        Double sales = sellerMapper.sumSalesBySeller(sellerId, startDate, endDate);
        return sales != null ? sales : 0.0;
    }

    /**
     * 分页查询商家列表
     * 
     * @param current 当前页码
     * @param size 每页大小
     * @return 商家列表
     */
    public Page<Map<String, Object>> getSellerPage(Long current, Long size) {
        log.info("分页查询商家列表: current={}, size={}", current, size);
        
        // 查询所有商家用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUserType, UserType.SELLER.getCode())
                .orderByDesc(User::getCreatedAt);
        
        Page<User> userPage = new Page<>(current, size);
        Page<User> result = userMapper.selectPage(userPage, wrapper);
        
        // 转换为Map格式（包含店铺信息）
        Page<Map<String, Object>> pageResult = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<Map<String, Object>> records = result.getRecords().stream()
                .map(user -> {
                    Map<String, Object> sellerInfo = sellerMapper.selectSellerStatistics(user.getId());
                    if (sellerInfo == null) {
                        sellerInfo = new java.util.HashMap<>();
                    }
                    sellerInfo.put("id", user.getId());
                    sellerInfo.put("username", user.getUsername());
                    sellerInfo.put("email", user.getEmail());
                    sellerInfo.put("name", user.getName());
                    sellerInfo.put("status", user.getStatus());
                    return sellerInfo;
                })
                .toList();
        pageResult.setRecords(records);
        
        return pageResult;
    }
}
