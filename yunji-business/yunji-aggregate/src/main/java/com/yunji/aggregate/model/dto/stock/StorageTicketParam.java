package com.yunji.aggregate.model.dto.stock;

import com.yunji.common.base.SqlConcatParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.util.List;


/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.params
 * @Title: StorageTicketParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-16 14:12:47      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorageTicketParam extends SqlConcatParam {

    @ApiModelProperty("页码")
    private Integer pageNum;

    @ApiModelProperty("数量")
    private Integer pageSize;

    @ApiModelProperty("通用编码")
    private String code;

    @ApiModelProperty("单据ID")
    private Long ticketId;

    @ApiModelProperty("单据编码")
    @Length(message = "单据编码不能超过{max}个字符", max = 20)
    private String ticketCode;

    @ApiModelProperty("业务类型 0-无 1-调拨单 2-坏返单 3-维修单 4-盘点单 5-生产单 6-采购单 7-退货单 8-废品单 9-其他 ")
    private Integer businessType;

    @ApiModelProperty("业务单ID")
    private Long businessId;

    @ApiModelProperty("业务单号")
    private String businessCode;

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("所属单位名称")
    private String belongName;

    @ApiModelProperty("父级所属ID")
    private Long parentId;

    @ApiModelProperty("所属单位Ids")
    private List<Long> belongIds;

    @ApiModelProperty("出入库类型 1-入库 2-出库")
    private Integer storageType;

    @ApiModelProperty("出入库状态 1-待出入库 2-已出入库 3-部分出入库 4-已取消")
    private Integer storageStatus;

    @ApiModelProperty("使用状态 0-启用 1-停用")
    private Integer useStatus;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String closeTime;

    @ApiModelProperty("搜索字段")
    private String searchField;

    // 产品设计调拨、坏返、采购、退货业务单才需要填写物流 前端需要通过该字段跳转页面 需要单独维护
    @ApiModelProperty("物流状态 0-需填写 1-不需填写")
    private Integer expressStatus;
}