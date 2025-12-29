package com.yunji.aggregate.cache;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.yunji.aggregate.mapper.ICommonMapper;
import com.yunji.common.model.cache.ContainerTypeCacheDTO;
import com.yunji.common.model.domain.SiteLocationDO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * @author : peter-zhu
 * @date : 2024/12/20 09:44
 * @description : TODO
 **/
@Component
public class AggregateCache {

    private static final long CACHE_TIME = 5;  // 缓存过期时间设置为5分钟
    private static final Logger log = LoggerFactory.getLogger(AggregateCache.class);  // 日志记录器

    private static ICommonMapper commonMapper;  // 数据库操作接口

    // 注入 ICommonMapper
    @Autowired
    protected void setCommonMapper(ICommonMapper commonMapper) {
        AggregateCache.commonMapper = commonMapper;
    }

    // 商品高度缓存
    public static LoadingCache<Long, BigDecimal> productHeightCache;
    // 容器高度缓存
    public static LoadingCache<String, BigDecimal> containerHeightCache;

    // 初始化缓存
    @PostConstruct
    public void init() {
        productHeightCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_TIME, TimeUnit.MINUTES)
                .build(new CacheLoader<Long, BigDecimal>() {
                    @Override
                    public BigDecimal load(Long productId) {
                        return commonMapper.getProductHeight(productId);  // 从数据库加载商品高度
                    }
                });
        containerHeightCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_TIME, TimeUnit.MINUTES)
                .build(new CacheLoader<String, BigDecimal>() {
                    @Override
                    public BigDecimal load(String typeCode) {
                        return commonMapper.getContainerHeight(typeCode);  // 从数据库加载容器高度
                    }
                });
    }

    // 获取商品高度
    public static BigDecimal getProductHeight(Long productId) {
        if (productId == null) return null;
        try {
            return productHeightCache.get(productId);
        } catch (ExecutionException e) {
            log.error(e.getMessage());
            return null;
        }
    }

    // 获取容器高度
    public static BigDecimal getContainerHeight(String typeCode) {
        if (!StringUtils.hasText(typeCode)) return null;
        try {
            return containerHeightCache.get(typeCode);
        } catch (ExecutionException e) {
            log.error(e.getMessage());
            return null;
        }
    }

    // 缓存：柜子类型、归属名称、代理名称、站点名称、位置名称等
    private static final Cache<String, ContainerTypeCacheDTO> cabinetTypeCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Long, String> belongNameCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Long, String> agentNameCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Long, String> siteNameCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Long, String> locationNameCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Long, SiteLocationDO> siteLocationCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Long, String> locationTypeNameCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Long, String> productNameCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    private static final Cache<Integer, String> productTypeNameCache = CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build();

    // 获取柜子类型名称
    public static String getContainerTypeName(String typeCode) {
        return getContainerType(typeCode).getTypeName();
    }

    // 获取柜子类型
    public static ContainerTypeCacheDTO getContainerType(String typeCode) {
        if (typeCode == null) return null;
        ContainerTypeCacheDTO cacheDTO = cabinetTypeCache.getIfPresent(typeCode);
        if (cacheDTO == null) {
            cacheDTO = commonMapper.getCabinetTypeCode(typeCode);  // 从数据库加载柜子类型
            if (cacheDTO != null) cabinetTypeCache.put(typeCode, cacheDTO);
        }
        return Optional.ofNullable(cacheDTO).orElse(new ContainerTypeCacheDTO());
    }

    // 获取归属名称
    public static String getBelongName(Long belongId) {
        if (belongId == null) return null;
        String ifPresent = belongNameCache.getIfPresent(belongId);
        if (ifPresent == null) {
            String belongName = commonMapper.getBelongName(belongId);  // 从数据库加载归属名称
            belongNameCache.put(belongId, belongName);
            return belongName;
        }
        return ifPresent;
    }

    // 获取代理名称
    public static String getAgentName(Long agentId) {
        if (agentId == null) return null;
        String ifPresent = agentNameCache.getIfPresent(agentId);
        if (ifPresent == null) {
            String agentName = commonMapper.getAgentName(agentId);  // 从数据库加载代理名称
            agentNameCache.put(agentId, agentName);
            return agentName;
        }
        return ifPresent;
    }

    // 获取站点名称
    public static String getSiteName(Long siteId) {
        if (siteId == null) return null;
        String ifPresent = siteNameCache.getIfPresent(siteId);
        if (ifPresent == null) {
            String siteName = commonMapper.getSiteName(siteId);  // 从数据库加载站点名称
            siteNameCache.put(siteId, siteName);
            return siteName;
        }
        return ifPresent;
    }

    // 获取位置名称
    public static String getLocationName(Long locationId) {
        if (locationId == null) return null;
        String ifPresent = locationNameCache.getIfPresent(locationId);
        if (ifPresent == null) {
            String locationName = commonMapper.getLocationName(locationId);  // 从数据库加载位置名称
            locationNameCache.put(locationId, locationName);
            return locationName;
        }
        return ifPresent;
    }

    // 获取位置详细信息
    public static SiteLocationDO getSiteLocation(Long locationId) {
        if (locationId == null) return null;
        SiteLocationDO ifPresent = siteLocationCache.getIfPresent(locationId);
        if (ifPresent == null) {
            SiteLocationDO siteLocation = commonMapper.getSiteLocation(locationId);  // 从数据库加载位置详细信息
            siteLocationCache.put(locationId, siteLocation);
            return siteLocation;
        }
        return ifPresent;
    }

    // 获取位置类型名称
    public static String getLocationTypeName(Long locationTypeId) {
        if (locationTypeId == null) return null;
        String ifPresent = locationTypeNameCache.getIfPresent(locationTypeId);
        if (ifPresent == null) {
            String locationTypeName = commonMapper.getLocationTypeName(locationTypeId);  // 从数据库加载位置类型名称
            locationTypeNameCache.put(locationTypeId, locationTypeName);
            return locationTypeName;
        }
        return ifPresent;
    }

    // 获取产品名称
    public static String getProductName(Long productId) {
        if (productId == null) return null;
        String ifPresent = productNameCache.getIfPresent(productId);
        if (ifPresent == null) {
            String productName = commonMapper.getProductName(productId);  // 从数据库加载产品名称
            productNameCache.put(productId, productName);
            return productName;
        }
        return ifPresent;
    }

    // 获取产品类型名称
    public static String getProductTypeName(Integer productTypeId) {
        if (productTypeId == null) return null;
        String ifPresent = productTypeNameCache.getIfPresent(productTypeId);
        if (ifPresent == null) {
            String productTypeName = commonMapper.getProductTypeName(productTypeId);  // 从数据库加载产品类型名称
            productTypeNameCache.put(productTypeId, productTypeName);
            return productTypeName;
        }
        return ifPresent;
    }
}
