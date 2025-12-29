package com.yunji.cabinet.cache;

import com.yunji.base.cache.BaseCache;
import com.yunji.cabinet.bo.CabinetTemplateBO;
import com.yunji.cabinet.bo.ContainerCellPriceBO;
import com.yunji.cabinet.bo.ContainerPriceBO;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.service.ICabinetTemplateService;
import com.yunji.cabinet.service.impl.CabinetBaseService;
import com.yunji.cabinet.service.impl.ContainerCellService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.cache.ContainerTypeCacheDTO;
import com.yunji.product.cache.ProductCache;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * CabinetCache：货柜/设备相关的“缓存聚合工具类”
 *
 * 设计意图（从代码行为推断）：
 * 1）对外提供一组静态方法，统一通过 imei/containerId/typeCode 等关键维度，快速获取：
 *    - 货柜基础信息（CabinetCacheDTO）
 *    - 货柜格子列表（ContainerCell）
 *    - 格子价格聚合结构（ContainerPriceBO：柜子信息 + 每个格子的价格/商品信息）
 *    - 柜子模板信息（CabinetTemplateBO）
 *    - 柜子类型信息（ContainerTypeCacheDTO：typeName/typeHeight 等）
 *
 * 2）通过 BaseCache / ProductCache / 各 Service 的缓存方法，把“分散的缓存数据”组装成前端/业务需要的聚合结构体。
 *
 * ⚠️重要说明（代码结构风险提示）：
 * - 本类采用“静态方法 + 静态 Service 依赖”的写法：
 *   通过 Spring 的 @Autowired setter 把 Bean 注入到 static 字段里，给 static 方法使用。
 * - 这种写法可以用，但要注意：
 *   1）static 字段在容器启动完成前可能为 null（极端情况下调用过早会 NPE）
 *   2）单元测试/多上下文环境下更容易出现注入不一致问题
 * - 你们的 FIXME：这里引用的 service 方法需要写入 redis 缓存
 *   说明目前“缓存命中率/缓存层级”可能还不完整，后续可统一做：
 *   Service -> Redis -> DB 的分层缓存策略。
 *
 * @author : peter-zhu
 * @date : 2025/1/15 13:42
 */
@Service
// FIXME：这里引用的 service 方法需要写入 redis 缓存（目前部分方法可能仅本地/DB/半缓存）
public class CabinetCache {

    /**
     * 货柜基础服务（类型信息/基础缓存等）
     * 说明：静态字段通过 setter 注入（见下方 @Autowired 方法）
     */
    private static CabinetBaseService cabinetBaseService;

    /**
     * 货柜服务（通过 imei 获取柜子缓存信息）
     * 说明：getCacheByImei(imei) 很可能是“查 Redis/本地缓存/DB”的聚合入口
     */
    private static ContainerService cabinetService;

    /**
     * 货柜格子服务（通过 containerId 获取格子列表缓存）
     * 说明：getCellListCache(containerId) 从命名上看已具备缓存能力
     */
    private static ContainerCellService cabinetCellService;

    /**
     * 柜子模板服务（查询模板信息）
     */
    private static ICabinetTemplateService templateService;

    // ------------------------------------------------------------------------
    // 1）对外核心能力：构建“柜子价格聚合结构体”
    // ------------------------------------------------------------------------

    /**
     * 构建“售卖柜每个格子的价格/商品归属”聚合结构体
     *
     * 输入：imei（设备芯片码）
     * 输出：ContainerPriceBO，包含：
     * - container：柜子基础信息（CabinetCacheDTO）
     * - cellPriceList：每个格子的“格子信息 + 商品归属信息(含价格等)”（ContainerCellPriceBO）
     *
     * 关键行为：
     * 1）先通过 imei 获取柜子缓存（含 containerId/belongId/typeCode 等）
     * 2）再通过 containerId 拉取格子列表（每格含 productId、ordinal 等）
     * 3）对每个格子：组合出 ContainerCellPriceBO(cell, ProductBelong)
     *    - ProductBelong 从 ProductCache.getProductBelong(belongId, productId) 获取
     *
     * 注意：
     * - getCabinet(imei) 可能返回 null（imei 未绑定/缓存未命中）
     *   当前代码未做 null 防御，若 cabinet==null 会 NPE（cabinet.getContainerId()）
     *   建议：上层调用前确保 imei 有效，或在此处加断言/返回空结构体。
     */
    public static ContainerPriceBO getCabinetPrice(String imei) {

        // 1）通过 imei 获取柜子基础缓存信息（含 containerId、belongId、点位信息等）
        CabinetCacheDTO cabinet = getCabinet(imei);

        // 2）初始化聚合结果
        ContainerPriceBO containerPrice = new ContainerPriceBO();
        containerPrice.setContainer(cabinet);

        // 3）获取柜子格子列表（缓存）
        //    containerId 是柜子/货柜主键，用于查询各货道/格子
        List<ContainerCell> cellList = getCellList(cabinet.getContainerId());

        // 4）构建 cellPriceList：每个格子一个 ContainerCellPriceBO（格子 + 商品归属/价格）
        List<ContainerCellPriceBO> cellPriceList = Lists.newArrayList();
        for (ContainerCell cell : cellList) {
            // ProductCache.getProductBelong(belongId, productId)：
            // - belongId：代理/归属主体（不同主体可能价格不同、商品不同）
            // - productId：格子绑定商品ID
            // 返回：商品归属信息（通常包含商品信息、价格策略、代理价等）
            cellPriceList.add(new ContainerCellPriceBO(
                    cell,
                    ProductCache.getProductBelong(cabinet.getBelongId(), cell.getProductId())
            ));
        }

        // 5）设置结果并返回
        containerPrice.setCellPriceList(cellPriceList);
        return containerPrice;
    }

    /**
     * 获取柜子名称（containerName）
     *
     * 说明：
     * - 通过 imei 先拿 CabinetCacheDTO
     * - 再从 CabinetCacheDTO 中取 containerName
     * - Optional.of(getCabinet(imei))：如果 getCabinet 返回 null，这里会直接 NPE
     *   建议改 Optional.ofNullable(getCabinet(imei)) 更安全
     */
    public static String getCabinetName(String imei) {
        //当前写法：Optional.of(...) 不能接收 null
        return Optional.of(getCabinet(imei)).map(CabinetCacheDTO::getContainerName).orElse(null);
    }

    // ------------------------------------------------------------------------
    // 2）Spring 注入：把 Bean 注入到 static 字段（供静态方法使用）
    // ------------------------------------------------------------------------

    /**
     * 注入柜子服务到静态字段
     * 说明：setter 注入触发时机为 Spring 容器创建 Bean 过程
     */
    @Autowired
    protected void setCabinetService(ContainerService cabinetService) {
        CabinetCache.cabinetService = cabinetService;
    }

    /**
     * 注入格子服务到静态字段
     */
    @Autowired
    protected void setCabinetCellService(ContainerCellService cabinetCellService) {
        CabinetCache.cabinetCellService = cabinetCellService;
    }

    /**
     * 注入模板服务到静态字段
     */
    @Autowired
    protected void setCabinetTemplateService(ICabinetTemplateService templateService) {
        CabinetCache.templateService = templateService;
    }

    /**
     * 注入基础服务到静态字段（类型信息等）
     */
    @Autowired
    protected void setCabinetBaseService(CabinetBaseService cabinetBaseService) {
        CabinetCache.cabinetBaseService = cabinetBaseService;
    }

    // ------------------------------------------------------------------------
    // 3）模板相关
    // ------------------------------------------------------------------------

    /**
     * 获取柜子模板 BO
     *
     * @param templateId 模板ID
     * @return CabinetTemplateBO（包含 cabinetTemplate 等信息）
     *
     * 说明：直接走 templateService.select(templateId)，从命名看可能走 DB/缓存
     */
    public static CabinetTemplateBO getCabinetTemplate(Long templateId) {
        return templateService.select(templateId);
    }

    /**
     * 根据 containerId 获取格子列表（缓存）
     *
     * @param containerId 货柜ID
     * @return 格子列表（每个格子包含 ordinal、productId、价格/库存等字段）
     *
     * 说明：getCellListCache(containerId) 从命名看：优先走缓存
     */
    public static List<ContainerCell> getCellList(Long containerId) {
        return cabinetCellService.getCellListCache(containerId);
    }

    /**
     * 获取模板名称
     *
     * @param templateId 模板ID
     * @return 模板名称 templateName
     *
     * ⚠️注意：
     * - getCabinetTemplate(templateId) 若返回 null，会 NPE
     * - getCabinetTemplate(...).getCabinetTemplate() 若为 null，也会 NPE
     * 建议做 Optional/断言防御
     */
    public static String getTemplateName(Long templateId) {
        return getCabinetTemplate(templateId).getCabinetTemplate().getTemplateName();
    }

    // ------------------------------------------------------------------------
    // 4）柜子缓存相关（核心：imei -> CabinetCacheDTO）
    // ------------------------------------------------------------------------

    /**
     * 根据 imei 获取柜子缓存信息（CabinetCacheDTO）
     *
     * 做了哪些“二次补全/装饰”：
     * 1）cabinetService.getCacheByImei(imei) 获取柜子基础缓存（可能来自 Redis/本地/DB）
     * 2）补全 agentName/siteName/locationName（通过 BaseCache 的静态方法反查名称）
     * 3）补全类型信息（typeName/typeHeight）（通过 getContainerType(typeCode) 获取）
     *
     * @param imei 设备IMEI
     * @return CabinetCacheDTO（可能为 null：imei 无效/未绑定/缓存未命中）
     */
    public static CabinetCacheDTO getCabinet(String imei) {

        // 1）通过 imei 查询柜子缓存 DTO
        CabinetCacheDTO cache = cabinetService.getCacheByImei(imei);

        // 2）缓存不存在直接返回 null（上层需要处理）
        if (cache == null) return null;

        // 3）补全：代理名称、站点名称、位置名称
        // BaseCache 很可能是公共基础缓存（agent/site/location 的 id->name 映射）
        cache.setAgentName(BaseCache.getAgentName(cache.getAgentId()));
        cache.setSiteName(BaseCache.getSiteName(cache.getSiteId()));
        cache.setLocationName(BaseCache.getSiteLocationName(cache.getLocationId()));

        // 4）补全：柜子类型信息（typeName/typeHeight）
        ContainerTypeCacheDTO containerType = getContainerType(cache.getTypeCode());
        if (containerType != null) {
            cache.setTypeName(containerType.getTypeName());
            cache.setTypeHeight(containerType.getTypeHeight());
        }

        return cache;
    }

    /**
     * 根据 imei 获取柜子类型编码 typeCode
     *
     * ⚠️注意：
     * - getCabinet(imei) 可能返回 null
     * - 当前写法 getCabinet(imei).getTypeCode() 会 NPE
     * 建议：Optional.ofNullable(getCabinet(imei)).map(...).orElse(null)
     */
    public static String getTypeCode(String imei) {
        return getCabinet(imei).getTypeCode();
    }

    // ------------------------------------------------------------------------
    // 5）类型缓存相关（typeCode -> ContainerTypeCacheDTO）
    // ------------------------------------------------------------------------

    /**
     * 获取类型缓存对象
     *
     * @param typeCode 类型编码
     * @return ContainerTypeCacheDTO（包含 typeName/typeHeight 等）
     *
     * 说明：cabinetBaseService.getTypeCacheById(typeCode) 从命名看应该走缓存/DB
     */
    public static ContainerTypeCacheDTO getContainerType(String typeCode) {
        return cabinetBaseService.getTypeCacheById(typeCode);
    }

    /**
     * 获取类型名称
     *
     * @param typeCode 类型编码
     * @return typeName（可能为 null）
     */
    public static String getTypeName(String typeCode) {
        return Optional.ofNullable(getContainerType(typeCode))
                .map(ContainerTypeCacheDTO::getTypeName)
                .orElse(null);
    }

    /**
     * 获取类型高度（可能用于前端展示/容量计算）
     *
     * @param typeCode 类型编码
     * @return typeHeight（BigDecimal，可能为 null）
     */
    public static BigDecimal getTypeHeight(String typeCode) {
        return Optional.ofNullable(getContainerType(typeCode))
                .map(ContainerTypeCacheDTO::getTypeHeight)
                .orElse(null);
    }
}
