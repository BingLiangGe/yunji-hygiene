package com.yunji.cabinet.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.vo.CellProductCountVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.mapper
 * @FileName CabinetCellMapper.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-01 19:50:14
 * @Description 货柜格子数据交互
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-01 19:50:14		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
public interface CabinetCellMapper extends MPJBaseMapper<ContainerCell> {

    @Select(" <script>   SELECT cc.product_id AS productId," +
            "               count(product_quantity)  AS nums" +
            "        FROM t_container_cell cc" +
            "                 LEFT JOIN" +
            "             t_container con" +
            "             ON cc.container_id = con.container_id" +
            "        WHERE cc.del_flag = 0" +
            "          AND con.del_flag = 0" +
            "          AND cc.`status` = 1" +
            "          AND con.belong_id = #{belongId}" +
            "        GROUP BY cc.product_id </script>")
    List<CellProductCountVO> countCellProduct(Long belongId);
}
