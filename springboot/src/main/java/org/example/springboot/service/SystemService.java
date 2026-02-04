package org.example.springboot.service;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.exception.BusinessException;
import org.example.springboot.mapper.SystemMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 系统配置业务逻辑层
 * 
 * @author system
 * @date 2025-01-27
 */
@Slf4j
@Service
public class SystemService {

    @Resource
    private SystemMapper systemMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CONFIG_CACHE_PREFIX = "system:config:";
    private static final int CONFIG_CACHE_EXPIRE_HOURS = 24;

    /**
     * 获取系统配置
     * 
     * @param configKey 配置键（可选，为空则返回所有配置）
     * @return 系统配置列表
     */
    public List<Map<String, Object>> getSystemConfigs(String configKey) {
        log.info("查询系统配置: configKey={}", configKey);
        
        String cacheKey = CONFIG_CACHE_PREFIX + (configKey != null ? configKey : "all");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取系统配置");
            return cached;
        }
        
        List<Map<String, Object>> configs = systemMapper.selectSystemConfigs(configKey);
        redisTemplate.opsForValue().set(cacheKey, configs, CONFIG_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return configs;
    }

    /**
     * 获取单个系统配置值
     * 
     * @param configKey 配置键
     * @return 配置值
     */
    public String getSystemConfigValue(String configKey) {
        log.debug("获取系统配置值: configKey={}", configKey);
        
        String cacheKey = CONFIG_CACHE_PREFIX + "value:" + configKey;
        String cached = (String) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        List<Map<String, Object>> configs = systemMapper.selectSystemConfigs(configKey);
        if (configs == null || configs.isEmpty()) {
            throw new BusinessException("系统配置不存在: " + configKey);
        }
        
        String value = (String) configs.get(0).get("configValue");
        redisTemplate.opsForValue().set(cacheKey, value, CONFIG_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return value;
    }

    /**
     * 更新系统配置
     * 
     * @param configKey 配置键
     * @param configValue 配置值
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSystemConfig(String configKey, String configValue) {
        log.info("更新系统配置: configKey={}, configValue={}", configKey, configValue);
        
        int result = systemMapper.updateSystemConfig(configKey, configValue);
        if (result <= 0) {
            throw new BusinessException("系统配置更新失败: " + configKey);
        }
        
        // 清除相关缓存
        clearConfigCache(configKey);
        
        log.info("系统配置更新成功: configKey={}", configKey);
    }

    /**
     * 获取地区列表
     * 
     * @param parentId 父级ID（可选，用于查询子地区）
     * @return 地区列表
     */
    public List<Map<String, Object>> getRegions(Long parentId) {
        log.info("查询地区列表: parentId={}", parentId);
        
        String cacheKey = CONFIG_CACHE_PREFIX + "regions:" + (parentId != null ? parentId : "all");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取地区列表");
            return cached;
        }
        
        List<Map<String, Object>> regions = systemMapper.selectRegions(parentId);
        redisTemplate.opsForValue().set(cacheKey, regions, CONFIG_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return regions;
    }

    /**
     * 获取系统参数
     * 
     * @param paramKey 参数键（可选）
     * @return 系统参数列表
     */
    public List<Map<String, Object>> getSystemParams(String paramKey) {
        log.info("查询系统参数: paramKey={}", paramKey);
        
        String cacheKey = CONFIG_CACHE_PREFIX + "params:" + (paramKey != null ? paramKey : "all");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cached = (List<Map<String, Object>>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.debug("从缓存获取系统参数");
            return cached;
        }
        
        List<Map<String, Object>> params = systemMapper.selectSystemParams(paramKey);
        redisTemplate.opsForValue().set(cacheKey, params, CONFIG_CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        
        return params;
    }

    /**
     * 更新系统参数
     * 
     * @param paramKey 参数键
     * @param paramValue 参数值
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSystemParam(String paramKey, String paramValue) {
        log.info("更新系统参数: paramKey={}, paramValue={}", paramKey, paramValue);
        
        int result = systemMapper.updateSystemParam(paramKey, paramValue);
        if (result <= 0) {
            throw new BusinessException("系统参数更新失败: " + paramKey);
        }
        
        // 清除相关缓存
        clearParamCache(paramKey);
        
        log.info("系统参数更新成功: paramKey={}", paramKey);
    }

    /**
     * 清除配置缓存
     */
    private void clearConfigCache(String configKey) {
        try {
            redisTemplate.delete(CONFIG_CACHE_PREFIX + configKey);
            redisTemplate.delete(CONFIG_CACHE_PREFIX + "value:" + configKey);
            redisTemplate.delete(CONFIG_CACHE_PREFIX + "all");
            log.debug("清除配置缓存完成: configKey={}", configKey);
        } catch (Exception e) {
            log.warn("清除配置缓存失败", e);
        }
    }

    /**
     * 清除参数缓存
     */
    private void clearParamCache(String paramKey) {
        try {
            redisTemplate.delete(CONFIG_CACHE_PREFIX + "params:" + paramKey);
            redisTemplate.delete(CONFIG_CACHE_PREFIX + "params:all");
            log.debug("清除参数缓存完成: paramKey={}", paramKey);
        } catch (Exception e) {
            log.warn("清除参数缓存失败", e);
        }
    }
}
