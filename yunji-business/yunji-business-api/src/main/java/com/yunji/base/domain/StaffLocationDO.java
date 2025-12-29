package com.yunji.base.domain;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("tr_staff_location")
public class StaffLocationDO extends BaseDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long staffId;
    private Long locationId;
    private String remarks;
}
