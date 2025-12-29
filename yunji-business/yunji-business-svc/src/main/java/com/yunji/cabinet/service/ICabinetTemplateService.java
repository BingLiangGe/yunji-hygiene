package com.yunji.cabinet.service;

import com.yunji.base.bo.ChangeBindBO;
import com.yunji.cabinet.bo.CabinetTemplateBO;
import com.yunji.cabinet.domain.CabinetTemplateDO;
import com.yunji.cabinet.dto.CabinetFiledDTO;

import java.util.List;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.service
 * @FileName ICabinetTemplateService.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-07 16:57:45
 * @Description 货柜模板接口
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-07 16:57:45		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public interface ICabinetTemplateService {

    /**
     * @param id 货柜模板ID
     * @return CabinetTemplate 货柜模板信息详情
     * @Title select
     * @Intro 获取货柜模板信息详情
     * @Date 2024-06-09 23:05:25.202
     */
    CabinetTemplateBO select(Long id);

    /**
     * @param template 货柜模板信息
     * @return boolean 创建结果
     * @Title create
     * @Intro 创建货柜模板信息
     * @Date 2024-06-09 23:06:20.799
     */
    boolean create(CabinetTemplateDO template);

    /**
     * @param template 货柜模板信息
     * @return boolean 更新结果
     * @Title update
     * @Intro 更新货柜模板信息
     * @Date 2024-06-09 23:06:54.270
     */
    boolean update(CabinetTemplateDO template);

    /**
     * @param map 更新参数
     * @Title changeAgent
     * @Desc 切换代理
     * @Date 2024-09-13 19:24:10.466
     * @Return boolean 更新结果
     */
    boolean changeAgent(ChangeBindBO bo);

    /**
     * @param ids 货柜模板ID数组
     * @return boolean 删除结果
     * @Title delete
     * @Intro 删除货柜模板信息
     * @Date 2024-06-09 23:01:34.421
     */
    boolean delete(Long... ids);

    /**
     * @param params 过滤条件
     * @Title searchTableField
     * @Desc 查找表字段信息
     * @Date 2024-08-26 14:00:27.048
     * @Return List<String> 匹配数据信息
     */
    List<String> searchTableField(CabinetFiledDTO params);

    CabinetTemplateDO getById(Long templateId);

    void deleteByBelongId(Long belongId);
}
