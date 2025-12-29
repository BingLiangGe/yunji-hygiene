package com.yunji.system.service.impl;

import com.yunji.common.annotation.DataSource;
import com.yunji.common.cache.RedisCache;
import com.yunji.common.constant.CacheCode;
import com.yunji.common.constant.UserCode;
import com.yunji.common.enums.common.DataSourceType;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.SysConfigDO;
import com.yunji.common.utils.StringUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.mapper.SysConfigMapper;
import com.yunji.system.service.ISysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Collection;
import java.util.List;

/**
 * 参数配置 服务层实现
 *
 * @author yunji
 */
@Service
public class SysConfigServiceImpl implements ISysConfigService {
    @Autowired
    private SysConfigMapper configMapper;

    @Autowired
    private RedisCache redisCache;


    /**
     * 项目启动时，初始化参数到缓存
     */
    @PostConstruct
    public void init() {
        loadingConfigCache();
    }

    /**
     * 查询参数配置信息
     *
     * @param configId 参数配置ID
     * @return 参数配置信息
     */
    @Override
    @DataSource(DataSourceType.MASTER)
    public SysConfigDO selectConfigById(Long configId) {
        SysConfigDO config = new SysConfigDO();
        config.setConfigId(configId);
        return configMapper.selectConfig(config);
    }

    /**
     * 根据键名查询参数配置信息
     *
     * @param configKey 参数key
     * @return 参数键值
     */
    @Override
    public String selectConfigByKey(String configKey) {
        String configValue = BeanUtils.getString(redisCache.get(getCacheKey(configKey)));
        if (BeanUtils.isNotNull(configValue)) {
            return configValue;
        }
        SysConfigDO config = new SysConfigDO();
        config.setConfigKey(configKey);
        SysConfigDO retConfig = configMapper.selectConfig(config);
        if (BeanUtils.isNotNull(retConfig)) {
            redisCache.set(getCacheKey(configKey), retConfig.getConfigValue());
            return retConfig.getConfigValue();
        }
        return "";
    }

    /**
     * 获取验证码开关
     *
     * @return true开启，false关闭
     */
    @Override
    public boolean selectCaptchaEnabled() {
        String captchaEnabled = selectConfigByKey("sys.account.captchaEnabled");
        if (BeanUtils.isNull(captchaEnabled)) {
            return true;
        }
        return BeanUtils.getBoolean(captchaEnabled);
    }

    /**
     * 查询参数配置列表
     *
     * @param config 参数配置信息
     * @return 参数配置集合
     */
    @Override
    public List<SysConfigDO> selectConfigList(SysConfigDO config) {
        return configMapper.selectConfigList(config);
    }

    /**
     * 新增参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int insertConfig(SysConfigDO config) {
        int row = configMapper.insertConfig(config);
        if (row > 0) {
            redisCache.set(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 修改参数配置
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public int updateConfig(SysConfigDO config) {
        SysConfigDO temp = configMapper.selectConfigById(config.getConfigId());
        if (!StringUtils.equals(temp.getConfigKey(), config.getConfigKey())) {
            redisCache.delete(getCacheKey(temp.getConfigKey()));
        }

        int row = configMapper.updateConfig(config);
        if (row > 0) {
            redisCache.set(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
        return row;
    }

    /**
     * 批量删除参数信息
     *
     * @param configIds 需要删除的参数ID
     */
    @Override
    public void deleteConfigByIds(Long[] configIds) {
        for (Long configId : configIds) {
            SysConfigDO config = selectConfigById(configId);
            if (StringUtils.equals(UserCode.YES, config.getConfigType())) {
                throw new ServiceException(String.format("内置参数【%1$s】不能删除 ", config.getConfigKey()));
            }
            configMapper.deleteConfigById(configId);
            redisCache.delete(getCacheKey(config.getConfigKey()));
        }
    }

    /**
     * 加载参数缓存数据
     */
    @Override
    public void loadingConfigCache() {
        List<SysConfigDO> configsList = configMapper.selectConfigList(new SysConfigDO());
        for (SysConfigDO config : configsList) {
            redisCache.set(getCacheKey(config.getConfigKey()), config.getConfigValue());
        }
    }

    /**
     * 清空参数缓存数据
     */
    @Override
    public void clearConfigCache() {
        Collection<String> keys = redisCache.keys(CacheCode.SYS_CONFIG_KEY + "*");
        redisCache.delete(keys);
    }

    /**
     * 重置参数缓存数据
     */
    @Override
    public void resetConfigCache() {
        clearConfigCache();
        loadingConfigCache();
    }

    /**
     * 校验参数键名是否唯一
     *
     * @param config 参数配置信息
     * @return 结果
     */
    @Override
    public boolean checkConfigKeyUnique(SysConfigDO config) {
        Long configId = BeanUtils.isNull(config.getConfigId()) ? -1L : config.getConfigId();
        SysConfigDO info = configMapper.checkConfigKeyUnique(config.getConfigKey());
        if (BeanUtils.isNotNull(info) && info.getConfigId().longValue() != configId.longValue()) {
            return UserCode.NOT_UNIQUE;
        }
        return UserCode.UNIQUE;
    }

    /**
     * 设置cache key
     *
     * @param configKey 参数键
     * @return 缓存键key
     */
    private String getCacheKey(String configKey) {
        return CacheCode.SYS_CONFIG_KEY + configKey;
    }
}
