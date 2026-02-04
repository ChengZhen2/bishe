package org.example.springboot.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 系统配置数据访问层
 * 
 * @author system
 * @date 2025-01-27
 */
@Mapper
public interface SystemMapper {

    /**
     * 查询系统配置
     * 
     * 注意：需要系统配置表支持，当前为占位方法
     * 
     * @param configKey 配置键（可选）
     * @return 系统配置列表
     */
    List<Map<String, Object>> selectSystemConfigs(@Param("configKey") String configKey);

    /**
     * 更新系统配置
     * 
     * @param configKey 配置键
     * @param configValue 配置值
     * @return 更新行数
     */
    int updateSystemConfig(@Param("configKey") String configKey,
                          @Param("configValue") String configValue);

    /**
     * 查询地区列表
     * 
     * 注意：需要地区表支持，当前为占位方法
     * 
     * @param parentId 父级ID（可选，用于查询子地区）
     * @return 地区列表
     */
    List<Map<String, Object>> selectRegions(@Param("parentId") Long parentId);

    /**
     * 查询系统参数
     * 
     * @param paramKey 参数键（可选）
     * @return 系统参数列表
     */
    List<Map<String, Object>> selectSystemParams(@Param("paramKey") String paramKey);

    /**
     * 更新系统参数
     * 
     * @param paramKey 参数键
     * @param paramValue 参数值
     * @return 更新行数
     */
    int updateSystemParam(@Param("paramKey") String paramKey,
                         @Param("paramValue") String paramValue);
}
