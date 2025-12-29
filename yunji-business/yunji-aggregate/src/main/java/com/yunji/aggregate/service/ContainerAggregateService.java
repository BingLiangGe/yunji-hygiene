package com.yunji.aggregate.service;

import com.yunji.aggregate.cache.AggregateCache;
import com.yunji.aggregate.mapper.IContainerAggregateMapper;
import com.yunji.aggregate.model.dto.container.CabinetParam;
import com.yunji.aggregate.model.dto.container.CabinetTemplateParams;
import com.yunji.aggregate.model.dto.container.CabinetUseTemplateParam;
import com.yunji.aggregate.model.vo.container.*;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.model.domain.SiteLocationDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.context.SystemContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ContainerAggregateService {
    @Resource
    private IContainerAggregateMapper aggregateMapper;

    public List<CabinetTemplateVO> searchTemplateVOList(CabinetTemplateParams template) {
        LoginInfo user = SystemContext.getUser();
        Long belongId = user.getBelongId();
        String userType = user.getUserType();
        if (BeanUtils.equals(userType, UserType.AGENT.getCode())) {
            template.setParentId(belongId);
        } else if (BeanUtils.equals(userType, UserType.SITE.getCode(), UserType.STAFF.getCode())) {
            template.setBelongId(belongId);
        }
        if (template.getTypeCode() == null && template.getQrcode() != null) {
            String typeCode = aggregateMapper.selectTypeCodeByQrcode(template.getQrcode());
            template.setTypeCode(typeCode);
        }
        List<CabinetTemplateVO> templateList = aggregateMapper.searchTemplateVOList(template);
        List<Long> templateIds = templateList.stream().map(CabinetTemplateVO::getTemplateId).collect(Collectors.toList());
        Map<Long, List<CabinetTemplateCellVO>> map = ConvertDataUtil.getGroupBy(() -> {
            return aggregateMapper.searchCabinetTemplateCellList(belongId, templateIds);
        }, CabinetTemplateCellVO::getTemplateId);
        templateList.forEach(t -> {
            Long templateId = t.getTemplateId();
            if (StringUtils.hasText(t.getTypeCode()))
                t.setTypeName(AggregateCache.getContainerTypeName(t.getTypeCode()));
            t.setList(map.get(templateId));
        });
        return templateList;
    }

    public CabinetStatisticsVO selectContainerByCode(String code) {
        if (BeanUtils.isNull(code)) {
            return null;
        }
        CabinetParam param = new CabinetParam();
        param.setQrCode(code);
        List<CabinetStatisticsVO> list = aggregateMapper.searchCabinetList(param);
        if (BeanUtils.isNull(list)) {
            return null;
        }
        CabinetStatisticsVO cabinet = list.get(0);
        handleCabinetPrice(cabinet);
        return cabinet;
    }

    private void handleCabinetPrice(CabinetStatisticsVO cabinet) {
        Long belongId = cabinet.getBelongId();
        Long cabinetId = cabinet.getContainerId();
        List<CabinetCellStatisticsVO> cells = aggregateMapper.searchCells(belongId, cabinetId);
        cabinet.setCells(cells);
    }

    /**
     * 柜子列表查询（带统计信息 + 可选附带格子/货道统计）
     *
     * 主要流程：
     * 1）根据当前登录人身份（员工/非员工）动态注入 belongId（数据隔离）
     * 2）查询柜子基础统计列表
     * 3）如果 isAll=true：只返回基础统计（不做缓存名称补充、也不查格子列表）——用于“只要快速列表”的场景
     * 4）否则：补齐 locationName / locationTypeName / typeName（走缓存）
     * 5）批量查询柜子下的格子统计（一次性查出所有柜子的 cells，避免 N+1）
     * 6）按 containerId 分组后回填到每个柜子 VO 中
     */
    public List<CabinetStatisticsVO> searchCabinet(CabinetParam cabinetParam) {

        // =========================
        // ① 权限/数据隔离：如果当前是员工，则只能看自己所属 belongId 的柜子；否则不限制 belongId
        //    说明：这里把 belongId 写回 cabinetParam，最终由 SQL 层进行过滤
        // =========================
        cabinetParam.setBelongId(SystemContext.isStaff() ? SystemContext.getBelongId() : null);

        // =========================
        // ② 查询柜子基础统计列表（一般是柜子维度的统计字段：数量、状态、告警等）
        // =========================
        List<CabinetStatisticsVO> cabinetList = aggregateMapper.searchCabinetList(cabinetParam);

        // =========================
        // ③ 如果参数指定“只查全部基础数据”（不补名称、不查格子），直接返回
        //    常用于：导出/分页列表/快速查询，不需要二次补全与附带明细
        // =========================
        if (cabinetParam.isAll()) {
            return cabinetList;
        }

        // =========================
        // ④ 补充一些“展示字段”（名称类字段），走缓存避免反复查库
        //    注意：仅当 locationId 不为空时才补充
        // =========================
        for (CabinetStatisticsVO vo : cabinetList) {

            // locationId 有值才进行地点相关补充
            if (BeanUtils.isNotNull(vo.getLocationId())) {

                // 4.1 地点名称（如：XX商场-1楼-男厕）
                vo.setLocationName(AggregateCache.getLocationName(vo.getLocationId()));

                // 4.2 获取地点实体（用于取 locationTypeId 等字段）
                SiteLocationDO siteLocation = AggregateCache.getSiteLocation(vo.getLocationId());

                // 4.3 地点类型名称（如：商场/写字楼/医院/学校……）
                vo.setLocationTypeName(AggregateCache.getLocationTypeName(siteLocation.getLocationTypeId()));

                // 4.4 柜子类型名称（按 typeCode 映射：如 20格柜/湿厕纸柜/换电柜……）
                vo.setTypeName(AggregateCache.getContainerTypeName(vo.getTypeCode()));
            }
        }

        // =========================
        // ⑤ 提取柜子ID集合，用于后续一次性批量查询格子/货道统计
        //    注意：这里如果 cabinetList 为空，cabinetIds 也是空集合，selectCells 通常应能处理
        // =========================
        List<Long> cabinetIds = cabinetList.stream()
                .map(CabinetStatisticsVO::getContainerId)
                .collect(Collectors.toList());

        // =========================
        // ⑥ 批量查询这些柜子下的格子统计（避免对每个柜子单独查一次造成 N+1）
        //    cells 每一条一般对应某个柜子的某个格子/货道统计数据
        // =========================
        List<CabinetCellStatisticsVO> cells = aggregateMapper.selectCells(cabinetIds);

        // =========================
        // ⑦ 把 cells 按 containerId 分组，形成：柜子ID -> 该柜子的格子列表
        // =========================
        Map<Long, List<CabinetCellStatisticsVO>> map = new HashMap<>();

        // computeIfAbsent：如果 map 里还没有这个柜子ID对应的 list，就先创建一个空 list
        // 然后把 cell 追加进去
        cells.forEach(cell ->
                map.computeIfAbsent(cell.getContainerId(), k -> new ArrayList<>()).add(cell)
        );

        // =========================
        // ⑧ 回填：把每个柜子的 cells 设置进去（柜子VO上挂格子列表）
        // =========================
        cabinetList.forEach(cabinet -> {

            // 当前柜子ID
            Long cabinetId = cabinet.getContainerId();

            // 如果这个柜子没有格子统计数据（比如没有格子、数据被过滤、或查询为空），直接跳过
            if (!map.containsKey(cabinetId)) {
                return;
            }

            // 回填格子列表
            cabinet.setCells(map.get(cabinetId));
        });

        // =========================
        // ⑨ 返回最终结果：柜子基础统计 +（可选）地点/类型名称 +（可选）格子统计列表
        // =========================
        return cabinetList;
    }

    public CabinetStatisticsVO selectCabinet(Long containerId) {
        CabinetParam param = new CabinetParam();
        Long belongId = SystemContext.getBelongId();
        param.setContainerId(containerId);
        param.setBelongId(belongId);
        CabinetStatisticsVO vo = aggregateMapper.selectCabinet(param);
        if (BeanUtils.isNotNull(vo.getLocationId())) {
            vo.setLocationName(AggregateCache.getLocationName(vo.getLocationId()));
            SiteLocationDO siteLocation = AggregateCache.getSiteLocation(vo.getLocationId());
            vo.setLocationTypeName(AggregateCache.getLocationTypeName(siteLocation.getLocationTypeId()));
        }
        handleCabinetPrice(vo);
        return vo;
    }

    public List<CabinetViewVO> viewContainerList(CabinetParam param) {
        if (SystemContext.isStaff()) {
            param.setUserId(SystemContext.getUserId());
        }
        return aggregateMapper.viewContainerList(param);
    }

    public List<SpecificCabinetVO> cabinetSpecificSearch(CabinetParam param) {
        return aggregateMapper.cabinetSpecificSearch(param);
    }

    public CabinetTemplateVO selectCabinetTemplate(Long id) {
        CabinetTemplateVO vo = aggregateMapper.selectTemplateVO(id);
        LoginInfo user = SystemContext.getUser();
        Long belongId = user.getBelongId();
        List<CabinetTemplateCellVO> cells = aggregateMapper.searchCabinetTemplateCellList(
                belongId, Collections.singletonList(vo.getTemplateId()));
        vo.setList(cells);
        return vo;
    }

    public List<ContainerUseTemplateVO> containerTemplateList(CabinetUseTemplateParam param) {
        return aggregateMapper.containerTemplateList(param);
    }

    public List<CabinetCellVO> getCellsByContainerId(Long containerId) {
        return aggregateMapper.getCellsByContainerId(containerId);
    }
}
