package com.yunji.product.mapper;

import cn.hutool.core.lang.Pair;
import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.product.domain.ProductDO;
import com.yunji.product.vo.ProductVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @Project yunji-hygiene
 * @Package com.yunji.product.mapper
 * @FileName ProductMapper.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * @Company com
 * @Version 1.0
 * @Since JDK1.8.0_201
 * @CreateTime 2024-04-01 23:38:08
 * @Description 商品信息数据交互
 * @Modification History
 * Author					History Time			Version			Description
 * -------------------------------------------------------------------------------
 * HuaAo				2024-04-01 23:38:08		1.0				1.0
 */
public interface ProductMapper extends MPJBaseMapper<ProductDO> {

    @Select("select product_name `key`,album_pics `value` from product where del_flag = 0 and id = #{productId}")
    Pair<String, String> getProductNameAndPics(@Param("productId") Long productId);

    @Select(" SELECT p.id,p.sku,p.publish_status AS publishStatus,p.product_type,p.product_height, " +
            "        p.unit_id,p.brand_id,p.product_name,p.sub_title,p.keywords," +
            "        p.note,p.album_pics,p.detail_html,p.important_attributes,p.other_attributes,p.sort," +
            "        p.unit_amount,p.grant_type, p.max_discount_price,p.min_discount_price,p.del_flag," +
            "        p.creator,p.create_name,p.create_time,p.updater,p.update_name,p.update_time," +
            "        pa.`status` AS accreditStatus,p.price , p.discount_price AS platform_price," +
            "        IFNULL( pa.cost_price, p.cost_price ) AS cost_price, " +
            "        IFNULL( pa.discount_price, p.discount_price ) AS discount_price, " +
            "        IFNULL( pa.discount_price, p.discount_price ) AS agent_discount_price, " +
            "        IFNULL( pa.agent_price, 0 ) AS agent_price, " +
            "        IFNULL( pa.each_amount, 0 ) AS each_amount, " +
            "        IFNULL( p.sale_amount, 0 ) AS sale_amount  " +
            "        FROM product p LEFT JOIN product_agent pa ON pa.product_id = p.id " +
            "        WHERE p.id = #{productId} AND pa.belong_id = #{belongId} AND p.del_flag =0 AND pa.del_flag = 0")
    ProductVO getByBelongId(@Param("productId") Long productId, @Param("belongId") Long belongId);
}
