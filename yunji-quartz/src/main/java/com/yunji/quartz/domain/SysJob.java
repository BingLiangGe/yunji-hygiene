package com.yunji.quartz.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.annotation.Excel;
import com.yunji.common.annotation.Excel.ColumnType;
import com.yunji.common.base.RuoYiBaseEntity;
import com.yunji.common.constant.Schedule;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.quartz.util.CronUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

;

/**
 * 定时任务调度表 sys_job
 *
 * @author yunji
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SysJob extends RuoYiBaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    @ApiModelProperty("任务ID")
    @Excel(name = "任务序号", cellType = ColumnType.NUMERIC)
    private Long jobId;

    /**
     * 任务名称
     */
    @ApiModelProperty("任务名称")
    @Excel(name = "任务名称")
    private String jobName;

    /**
     * 任务组名
     */
    @ApiModelProperty("任务组名")
    @Excel(name = "任务组名")
    private String jobGroup;

    /**
     * 调用目标字符串
     */
    @ApiModelProperty("调用目标字符串")
    @Excel(name = "调用目标字符串")
    private String invokeTarget;

    /**
     * cron执行表达式
     */
    @ApiModelProperty("cron执行表达式")
    @Excel(name = "执行表达式 ")
    private String cronExpression;

    /**
     * cron计划策略
     */
    @ApiModelProperty("cron计划策略")
    @Excel(name = "计划策略 ", readConverterExp = "0=默认,1=立即触发执行,2=触发一次执行,3=不触发立即执行")
    private String misfirePolicy = Schedule.MISFIRE_DEFAULT;

    /**
     * 是否并发执行（0允许 1禁止）
     */
    @ApiModelProperty("是否并发执行（0允许 1禁止）")
    @Excel(name = "并发执行", readConverterExp = "0=允许,1=禁止")
    private String concurrent;

    /**
     * 任务状态（0正常 1暂停）
     */
    @ApiModelProperty("任务状态（0正常 1暂停）")
    @Excel(name = "任务状态", readConverterExp = "0=正常,1=暂停")
    private String status;


    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;

    private String remark;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public Date getNextValidTime() {
        if (BeanUtils.isNotNull(cronExpression)) {
            return CronUtils.getNextExecution(cronExpression);
        }
        return null;
    }


    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("jobId", getJobId())
                .append("jobName", getJobName())
                .append("jobGroup", getJobGroup())
                .append("cronExpression", getCronExpression())
                .append("nextValidTime", getNextValidTime())
                .append("misfirePolicy", getMisfirePolicy())
                .append("concurrent", getConcurrent())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
