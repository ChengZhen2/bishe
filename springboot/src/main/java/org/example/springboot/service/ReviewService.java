package org.example.springboot.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.ShopProduct;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.ProductReviewMapper;
import org.example.springboot.mapper.ShopProductMapper;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 审核流程业务逻辑层
 * 
 * @author system
 * @date 2025-01-27
 */
@Slf4j
@Service
public class ReviewService {

    @Resource
    private ProductReviewMapper productReviewMapper;

    @Resource
    private ShopProductMapper shopProductMapper;

    /**
     * 分页查询待审核商品列表
     * 
     * @param current 当前页码
     * @param size 每页大小
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 待审核商品列表
     */
    public Page<Map<String, Object>> getPendingReviewPage(Long current, Long size, 
                                                          String startDate, String endDate) {
        log.info("分页查询待审核商品列表: current={}, size={}", current, size);
        
        // 查询待审核商品（状态为0下架）
        List<Map<String, Object>> pendingProducts = productReviewMapper.selectPendingReviewProducts(
                0, startDate, endDate);
        
        // 手动分页
        int start = (int) ((current - 1) * size);
        int end = (int) Math.min(start + size, pendingProducts.size());
        List<Map<String, Object>> pageData = pendingProducts.subList(start, end);
        
        Page<Map<String, Object>> page = new Page<>(current, size);
        page.setRecords(pageData);
        page.setTotal(pendingProducts.size());
        
        return page;
    }

    /**
     * 审核通过商品
     * 
     * @param productId 商品ID
     * @param reviewComment 审核意见
     */
    @Transactional(rollbackFor = Exception.class)
    public void approveProduct(String productId, String reviewComment) {
        Long reviewerId = JwtTokenUtils.getCurrentUserId();
        log.info("审核通过商品: productId={}, reviewerId={}, comment={}", 
                productId, reviewerId, reviewComment);
        
        ShopProduct product = shopProductMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 商品上架
        product.setStatus(1);
        shopProductMapper.updateById(product);
        
        // TODO: 记录审核日志
        // recordReviewLog(productId, reviewerId, 1, reviewComment);
        
        log.info("商品审核通过成功: productId={}", productId);
    }

    /**
     * 审核拒绝商品
     * 
     * @param productId 商品ID
     * @param reviewComment 审核意见
     */
    @Transactional(rollbackFor = Exception.class)
    public void rejectProduct(String productId, String reviewComment) {
        Long reviewerId = JwtTokenUtils.getCurrentUserId();
        log.info("审核拒绝商品: productId={}, reviewerId={}, comment={}", 
                productId, reviewerId, reviewComment);
        
        ShopProduct product = shopProductMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 商品保持下架状态（已经是0，不需要修改）
        
        // TODO: 记录审核日志
        // recordReviewLog(productId, reviewerId, 2, reviewComment);
        
        log.info("商品审核拒绝成功: productId={}", productId);
    }

    /**
     * 查询审核历史
     * 
     * @param productId 商品ID（可选）
     * @param reviewerId 审核人ID（可选）
     * @param reviewResult 审核结果（可选）
     * @return 审核历史记录
     */
    public List<Map<String, Object>> getReviewHistory(String productId, Long reviewerId, Integer reviewResult) {
        log.info("查询审核历史: productId={}, reviewerId={}, reviewResult={}", 
                productId, reviewerId, reviewResult);
        
        // TODO: 需要审核日志表支持
        // return productReviewMapper.selectReviewHistory(productId, reviewerId, reviewResult);
        
        return List.of();
    }

    /**
     * 统计待审核商品数量
     * 
     * @return 待审核商品数量
     */
    public Long countPendingReviewProducts() {
        return productReviewMapper.countPendingReviewProducts();
    }

    /**
     * 计算审核通过率
     * 
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 审核通过率
     */
    public Double calculateApprovalRate(String startDate, String endDate) {
        Double rate = productReviewMapper.calculateApprovalRate(startDate, endDate);
        return rate != null ? rate : 0.0;
    }

    /**
     * 记录审核日志（待实现）
     * 
     * @param productId 商品ID
     * @param reviewerId 审核人ID
     * @param reviewResult 审核结果 1通过 2拒绝
     * @param reviewComment 审核意见
     */
    private void recordReviewLog(String productId, Long reviewerId, Integer reviewResult, String reviewComment) {
        // TODO: 实现审核日志记录
        // 需要创建审核日志表：product_review_log
        log.debug("记录审核日志: productId={}, reviewerId={}, result={}, comment={}", 
                productId, reviewerId, reviewResult, reviewComment);
    }
}
