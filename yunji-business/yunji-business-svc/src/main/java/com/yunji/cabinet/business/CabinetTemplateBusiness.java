package com.yunji.cabinet.business;

import com.yunji.base.cache.BaseCache;
import com.yunji.cabinet.bo.CabinetTemplateBO;
import com.yunji.cabinet.bo.CapacityCeilingBO;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.domain.CabinetTemplateCellDO;
import com.yunji.cabinet.domain.CabinetTemplateDO;
import com.yunji.cabinet.dto.CabinetFiledDTO;
import com.yunji.cabinet.dto.TemplateDTO;
import com.yunji.cabinet.service.ICabinetTemplateCellService;
import com.yunji.cabinet.service.ICabinetTemplateService;
import com.yunji.cabinet.vo.TemplateCellVO;
import com.yunji.cabinet.vo.TemplateVO;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.model.cache.ContainerTypeCacheDTO;
import com.yunji.common.model.cache.ProductAgentCacheDTO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.product.cache.ProductCache;
import com.yunji.system.service.TokenService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Package com.yunji.web.business
 * FileName:	CabinetTemplateBusiness.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-07 16:57:15
 * Description:
 * 货柜模板业务处理
 * Modification History:
 * Author					Date						Version			Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-07 16:57:15			1.0				1.0 Version
 */
@Component
public class CabinetTemplateBusiness extends BaseBusiness {

    @Resource
    ICabinetTemplateService templateService;

    @Resource
    ICabinetTemplateCellService templateCellService;

    @Resource
    TokenService tokenService;

    /**
     * @param params 参数信息
     * @Title handleParam
     * @Desc 处理用户参数信息
     * @Date 2024-09-09 16:19:42.109
     */
    private void handleParam(CabinetFiledDTO params) {
        LoginInfo user = tokenService.getUser();
        Long belongId = user.getBelongId();
        String userType = user.getUserType();
        String userText = UserType.getText(userType);
        logs.info("【货柜模板】当前用户所属ID:{}, 用户类型={}:{}", belongId, userType, userText);

        if (BeanUtils.equals(userType, UserType.AGENT.getCode())) {
            params.setParentId(belongId);
        }
        if (BeanUtils.equals(userType, UserType.SITE.getCode(), UserType.STAFF.getCode())) {
            params.setBelongId(belongId);
        }
    }

    public CabinetTemplateBO selectTemplateById(Long id) {
        return templateService.select(id);
    }


    @Transactional
    public TemplateVO selectTemplateVOById(Long templateId) {
        CabinetTemplateBO templateBO = templateService.select(templateId);
        List<CabinetTemplateCellDO> cellList = templateBO.getCellList();
        List<Long> productIds = ConvertDataUtil.list2FieldList(cellList, CabinetTemplateCellDO::getProductId);
        TemplateVO templateVO = new TemplateVO();
        BeanUtils.clone(templateBO.getCabinetTemplate(), templateVO);
        List<ProductAgentCacheDTO> paList = ProductCache.getProductAgent(templateBO.getCabinetTemplate().getBelongId(), productIds);
        Map<Long, ProductAgentCacheDTO> productMap = ConvertDataUtil.list2Map(paList, ProductAgentCacheDTO::getProductId);
        List<TemplateCellVO> cellVOList = new ArrayList<>();
        for (CabinetTemplateCellDO cellDO : cellList) {
            TemplateCellVO vo = new TemplateCellVO();
            Long productId = cellDO.getProductId();
            ProductAgentCacheDTO cacheDTO = productMap.get(productId);
            vo.setProductName(cacheDTO.getProductName());
            vo.setProductId(productId);
            vo.setAlbumPics(ProductCache.getAlbumPics(productId));
            vo.setPrice(cacheDTO.getPrice());
            vo.setOrdinal(cellDO.getOrdinal());
            vo.setCostPrice(cacheDTO.getCostPrice());
            vo.setDiscountPrice(cacheDTO.getDiscountPrice());
            vo.setProductType(ProductCache.getProductType(productId));
            vo.setCeilingQuantity(CabinetCalculate.getCapacityCeiling(new CapacityCeilingBO(templateBO.getCabinetTemplate().getTypeCode(), productId)));
            cellVOList.add(vo);
        }
        templateVO.setTypeCodeName(CabinetCache.getTypeName(templateVO.getTypeCode()));
        templateVO.setList(cellVOList);
        return templateVO;
    }

    /**
     * @Title checkContainerShape
     * @Desc 校验货柜形状信息
     * @Date 2024-04-09 14:51:38
     * @Param template 货柜模版
     */
    private void checkContainerShape(CabinetTemplateDO template) {
        ContainerTypeCacheDTO type = CabinetCache.getContainerType(template.getTypeCode());
        List<CabinetTemplateCellDO> cells = template.getList();
        Assert.isTrue(BeanUtils.isNotNull(cells), "请添加模板商品信息");
        int count = cells.size();
        Assert.isTrue((type.getNums() == count), "模板货柜商品请补充完整");
        template.setNums(type.getNums());
    }

    /**
     * 创建货柜模板（含模板格子明细）
     *
     * 关键点说明：
     * 1）@Transactional：确保“模板主表 + 模板格子明细表”要么全部成功，要么全部回滚，避免出现“主表有数据、明细缺失”或“明细脏数据”的情况。
     * 2）流程：参数校验 -> 获取登录用户 -> 解析用户归属 -> 回填模板字段 -> 插入主表 -> 批量插入格子明细 -> 返回模板ID
     */
    @Transactional
    public Long create(CabinetTemplateDO template) {

        // ===================== 1. 参数/业务校验（前置校验） =====================
        // 校验模板“货柜形态/柜体结构”等是否符合规则（例如：层数、列数、格口布局、形状合法性等）
        // 如果不合法，方法内部一般会抛异常，中断创建流程
        checkContainerShape(template);

        // 取出前端传入的模板格子列表（格口定义）
        // 注意：这里 cells 可能为 null 或为空，取决于前端传参是否完整，建议在 checkContainerShape 或此处做非空校验
        List<CabinetTemplateCellDO> cells = template.getList();

        // ===================== 2. 获取当前登录用户与归属信息 =====================
        // 从 token 中解析当前登录用户信息（包含 belongId、userType 等）
        LoginInfo user = tokenService.getUser();

        // 当前用户所属单位ID（通常是：集团/代理/站点/门店等业务归属的唯一标识）
        Long belongId = user.getBelongId();

        // 用户类型（例如：平台管理员、代理商、站点、员工等）
        String userType = user.getUserType();

        // 通过枚举将 userType 转成可读文本，方便日志查看
        String userText = UserType.getText(userType);

        // 记录日志：便于排查“谁在什么归属下创建了模板”
        logs.info("【货柜模板】当前用户所属ID:{},用户类型={}:{}", belongId, userType, userText);

        // ===================== 3. 校验 belong 信息并解析站点/代理 =====================
        // 从缓存中获取 belong 信息（避免频繁查库），返回 belong 对象
        BelongDO belong = BaseCache.getBelong(belongId);

        // 断言：必须能查到 belong，否则说明 token 归属异常/缓存未加载/数据缺失
        Assert.isTrue(BeanUtils.isNotNull(belong), "未找到用户所属单位信息");

        // belong 里一般会挂载“站点ID / 代理ID”等组织结构字段
        Long siteId = belong.getSiteId();
        Long agentId = belong.getAgentId();

        // ===================== 4. 回填模板的归属字段（防止前端篡改） =====================
        // 说明：这些字段强烈建议以后端为准，避免前端传入恶意 belongId/siteId/agentId 导致越权写入
        template.setAgentId(agentId);     // 代理ID：模板归属到哪个代理
        template.setSiteId(siteId);       // 站点ID：模板归属到哪个站点
        template.setBelongId(belongId);   // 所属单位ID：以当前登录用户为准
        template.setUserType(userType);   // 创建该模板的用户类型（或模板适用的用户类型）

        // ===================== 5. 插入模板主表 =====================
        // templateService.create(template) 通常会执行 insert
        // 关键：insert 成功后，template 对象应该会被回填 templateId（如 MyBatis useGeneratedKeys 或返回主键）
        Assert.isTrue(templateService.create(template), "添加失败");

        // ===================== 6. 插入模板格子明细（逐条插入） =====================
        // 将每个格口绑定到刚刚插入的模板ID
        // 注意：这里采用逐条插入；如果格子数量较多，建议改为 batchInsert 提升性能
        for (CabinetTemplateCellDO cell : cells) {

            // 将格子记录关联到模板主键
            cell.setTemplateId(template.getTemplateId());

            // 新建一个对象用于入库，避免直接复用入参对象造成副作用（例如被 MyBatis 缓存、或后续继续使用）
            CabinetTemplateCellDO create = new CabinetTemplateCellDO();

            // 将 cell 属性克隆到 create（深/浅拷贝取决于 BeanUtils.clone 实现）
            BeanUtils.clone(cell, create);

            // 将明细主键置空：确保走“新增”而不是“更新”
            // （有些场景前端可能带了 cellId，置空可以避免误更新/主键冲突）
            create.setCellId(null);

            // 插入格子明细表
            Assert.isTrue(templateCellService.create(create), "添加失败");
        }

        // ===================== 7. 返回模板主键 =====================
        // 返回刚插入的模板ID给调用方（Controller/上层业务），用于后续查询/展示
        return template.getTemplateId();
    }


    @Transactional
    public boolean update(TemplateDTO template) {
        Long templateId = template.getTemplateId();
        logs.info("【货柜模板】货柜模板ID:{}", templateId);
        Assert.isTrue(BeanUtils.isNotNull(templateId), "未找到模板信息");

        CabinetTemplateDO createTemplate = new CabinetTemplateDO();
        BeanUtils.clone(template, createTemplate);
        checkContainerShape(createTemplate);
        List<CabinetTemplateCellDO> cells = template.getList();

        Assert.isTrue(templateService.update(createTemplate), "更新失败");
        Assert.isTrue(templateCellService.deleteByTemplateIds(template.getTemplateId()), "更新失败");
        for (CabinetTemplateCellDO cell : cells) {
            cell.setTemplateId(templateId);
            CabinetTemplateCellDO create = new CabinetTemplateCellDO();
            BeanUtils.clone(cell, create);
            create.setCellId(null);
            templateCellService.create(create);
        }
        return true;
    }

    /**
     * @param ids 模板ID数组
     * @Title delete
     * @Desc 删除模板信息
     * @Date 2024-08-26 14:50:42.310
     */
    @Transactional
    public void delete(Long... ids) {
        Assert.isTrue(templateCellService.deleteByTemplateIds(ids), "删除失败");
        Assert.isTrue(templateService.delete(ids), "删除失败");
    }

    /**---------------------------------------------搜索栏-----------------------------------------------*/

    /**
     * @param createName 创建人名称
     * @Title searchCreateName
     * @Desc 创建人搜索
     * @Date 2024-08-24 16:15:10.081
     * @Return List<String> 匹配名称
     */
    public List<String> searchCreateName(String createName) {
        Assert.isTrue((createName.length() <= 15), "输入的账号名称不合规");

        CabinetFiledDTO params = new CabinetFiledDTO();
        params.setSearchFiled("t.create_name");
        params.setCreateName(createName);
        handleParam(params);
        List<String> list = templateService.searchTableField(params);
        return BeanUtils.isNotNull(list) ? list : Collections.emptyList();
    }

}
