package com.yunji.common;

import com.yunji.common.utils.JsonUtil;
import com.yunji.system.config.mybatis.SqlParseEngine;
import org.junit.Before;
import org.junit.Test;

/**
 * @author : peter-zhu
 * @date : 2024/11/19 15:01
 * @description : TODO
 **/
public class JSqlParserTest {

    private static final String TABLE_NAME_A = "peter_zhu";

    private static final String TABLE_NAME_B = "denny_liu";

    private static final String TABLE_NAME_C = "hai_cao";

    private static String sql = null;

    @Before
    public void setUp() throws Exception {
        sql = "select * from " + TABLE_NAME_A + " as a," + TABLE_NAME_B + " b," + TABLE_NAME_C + " c where a.id=b.id and b.id=c.id order by id desc limit 10";
        String sql2 = "select * from " + TABLE_NAME_A + " as a left join " + TABLE_NAME_B + " b on a.id = b.id inner join " + TABLE_NAME_C + " c on c.id = b.id ";
        sql2 = " SELECT\n" +
                "            c.container_id,\n" +
                "            c.container_name,\n" +
                "            c.chip_sn,\n" +
                "            c.chip_imei,\n" +
                "            c.qrcode,\n" +
                "            c.online_status,\n" +
                "            c.online_time,\n" +
                "            c.offline_time,\n" +
                "            c.use_status,\n" +
                "            c.use_time,\n" +
                "            c.type_id,\n" +
                "            c.type_name,\n" +
                "            c.shape_id,\n" +
                "            c.nums,\n" +
                "            c.template_id,\n" +
                "            c.belong_id,\n" +
                "            c.agent_id,\n" +
                "            c.manager_id,\n" +
                "            c.staff_id,\n" +
                "            c.bind_time,\n" +
                "            c.del_flag,\n" +
                "            c.creator,\n" +
                "            c.create_name,\n" +
                "            c.create_time,\n" +
                "            c.updater,\n" +
                "            c.update_name,\n" +
                "            c.update_time,\n" +
                "            cs.shape_name,\n" +
                "            t.template_name,\n" +
                "            u.agent_name,\n" +
                "            su.staff_name,\n" +
                "            su.staff_tel,\n" +
                "            s.id AS site_id,\n" +
                "            s.site_name,\n" +
                "            s.province_code,\n" +
                "            s.province_name,\n" +
                "            s.city_code,\n" +
                "            s.city_name,\n" +
                "            s.county_code,\n" +
                "            s.county_name,\n" +
                "            s.region,\n" +
                "            s.address,\n" +
                "            IFNULL( o.total_count, 0 ) AS total_count,\n" +
                "            IFNULL( o.total_amount, 0 ) AS total_amount\n" +
                "        FROM\n" +
                "            t_container c\n" +
                "            LEFT JOIN v3_belong b ON c.belong_id = b.belong_id\n" +
                "            LEFT JOIN t_container_shape cs ON c.shape_id = cs.shape_id\n" +
                "            LEFT JOIN template t ON c.template_id = t.template_id\n" +
                "            LEFT JOIN s_agent_user u ON b.agent_id = u.id\n" +
                "            LEFT JOIN t_site s ON b.site_id = s.id\n" +
                "            LEFT JOIN staff su ON c.staff_id = su.id\n" +
                "            LEFT JOIN (\n" +
                "                SELECT\n" +
                "                    count(*) AS total_count,\n" +
                "                    IFNULL( sum( actual_amount ), 0 ) AS total_amount,\n" +
                "                    container_id\n" +
                "                FROM\n" +
                "                    t_order\n" +
                "                WHERE\n" +
                "                    order_status IN ( 1, 2, 3, 4, 5 )\n" +
                "                GROUP BY\n" +
                "                    container_id\n" +
                "            ) o ON c.container_id = o.container_id";
        sql = "SELECT\n" +
                "            p.id,\n" +
                "            p.sku,\n" +
                "            p.publish_status,\n" +
                "            p.product_type,\n" +
                "            p.unit_id,\n" +
                "            p.brand_id,\n" +
                "            ut.unit_name,\n" +
                "            bt.brand_name,\n" +
                "            p.product_name,\n" +
                "            p.sub_title,\n" +
                "            p.keywords,\n" +
                "            p.note,\n" +
                "            p.album_pics,\n" +
                "            p.detail_html,\n" +
                "            p.important_attributes,\n" +
                "            p.other_attributes,\n" +
                "            p.sort,\n" +
                "            p.unit_amount,\n" +
                "            p.grant_type,\n" +
                "            p.max_discount_price,\n" +
                "            p.min_discount_price,\n" +
                "            p.del_flag,\n" +
                "            p.creator,\n" +
                "            p.create_name,\n" +
                "            p.create_time,\n" +
                "            p.updater,\n" +
                "            p.update_name,\n" +
                "            p.update_time,\n" +
                "            pa.`status` AS accreditStatus,\n" +
                "            IFNULL( pa.price, p.price ) AS price,\n" +
                "            p.discount_price AS platform_price,\n" +
                "            IFNULL( pa.cost_price, p.cost_price ) AS cost_price,\n" +
                "            IFNULL( pa.discount_price, p.discount_price ) AS discount_price,\n" +
                "            IFNULL( pa.discount_price, p.discount_price ) AS agent_discount_price,\n" +
                "            IFNULL( pa.agent_price, 0 ) AS agent_price,\n" +
                "            IFNULL( pa.each_amount, 0 ) AS each_amount,\n" +
                "            IFNULL( t1.agent_nums, 0 ) AS agent_nums,\n" +
                "            IFNULL( p.sale_amount, 0 ) AS sale_amount,\n" +
                "            (\n" +
                "                 SELECT\n" +
                "                    count( 1 ) AS nums\n" +
                "                 FROM\n" +
                "                    v3_belong b LEFT JOIN t_order o ON b.belong_id = o.belong_id\n" +
                "                 WHERE\n" +
                "                    b.del_flag = 0 AND order_status  AND o.product_id is not NULL\n" +
                "         \t\t\tAND o.product_id = p.id\n" +
                "            ) AS sale,\n" +
                "            IFNULL((\n" +
                "                SELECT\n" +
                "                   IFNULL(sum(sto.usable_stock),0)\n" +
                "                FROM\n" +
                "                   v3_stock_table sto\n" +
                "                WHERE sto.del_flag = 0 AND p.id = sto.product_id\n" +
                "            ) ,0)AS usableStock\n" +
                "        FROM\n" +
                "            product p LEFT JOIN product_agent pa ON pa.product_id = p.id\n" +
                "            LEFT JOIN ( SELECT count(agent_id) AS agent_nums , product_id FROM product_agent WHERE `status` = 0 AND user_type = 11 AND del_flag = 0 GROUP BY product_id) t1 ON t1.product_id = p.id\n" +
                "            LEFT JOIN v3_unit_table ut ON ut.unit_id = p.unit_id\n" +
                "            LEFT JOIN v3_brand_table bt ON bt.brand_id = p.brand_id";

        sql = "SELECT count(0) FROM (SELECT ord.*, tra.trade_type, tra.trade_status, tra.trade_code FROM t_order ord LEFT JOIN t_trade tra ON tra.order_code = ord.order_code WHERE tra.trade_type = 11 AND ord.order_status NOT IN (3, 4, 5) UNION SELECT ord.*, tra.trade_type, tra.trade_status, tra.trade_code FROM t_order ord LEFT JOIN t_trade tra ON tra.trade_code = ord.refund_code WHERE ord.order_status IN (3, 4, 5)) ttt LEFT JOIN v3_belong b ON ttt.belong_id = b.belong_id";
    }


    @Test
    public void test() {
        try {
            System.out.println(JsonUtil.toJsonString(SqlParseEngine.tableInfo.getTableMap(sql)));
//            long belongId = 100L;
//            String concatSql = " exists (select 1 from v3_belong where parent_id=" + belongId + " and belong_id={0}.belong_id)";
//            SqlParseEngine build = SqlParseEngine.builder().concatSql(concatSql).children(false).column("belong_id").deep(0).build();
//            PlainSelect plainSelect = build.addConditionToSql(sql);
//            System.out.println("修改sql:"+plainSelect);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


//    private static String getAliasName(Alias alias) {
//        if (alias != null)
//            return alias.getName();
//        return null;
//    }
//
//    private static final String concat_sql = " belong_id = 'hua_ao_tian' ";
//
//    private static final String POINT = ".";
//
//    private static Map<String, String> getTableMap(String sql, boolean children) throws JSQLParserException {
//        Map<String, String> map = Maps.newHashMap();
//        PlainSelect plainSelect = (PlainSelect) CCJSqlParserUtil.parse(sql);
//        Table fromItem = (Table) plainSelect.getFromItem();
//        map.put(fromItem.getName(), getAliasName(fromItem.getAlias()));
//        List<Join> joins = plainSelect.getJoins();
//        if (joins != null) {
//            for (Join join : joins) {
//                if (join.getRightItem() instanceof Table) {
//                    Table f = (Table) join.getFromItem();
//                    map.put(f.getName(), getAliasName(f.getAlias()));
//                } else if (children && join.getRightItem() instanceof ParenthesedSelect) {
//                    ParenthesedSelect childSelect = (ParenthesedSelect) join.getFromItem();
//                    Map<String, String> tableAndAlias = getTableMap(childSelect.getSelect().toString(), true);
//                    map.putAll(tableAndAlias);
//                }
//            }
//        }
//        return map;
//    }
//
//    private static Map<String, String> getTableMap(String sql) throws JSQLParserException {
//        return getTableMap(sql, false);
//    }
//
//
//    private static Select addConditionToPlainSelect(Select select, boolean children) throws JSQLParserException {
//        if (select instanceof PlainSelect) {
//            PlainSelect plainSelect = (PlainSelect) select;
//            FromItem fromItem = plainSelect.getFromItem();
//            if (fromItem instanceof Table) {
//                Table fromTable = (Table) fromItem;
//                addConditionToSelect(plainSelect, fromTable);
//            }
//            List<Join> joins = plainSelect.getJoins();
//            if (joins != null) {
//                for (Join join : joins) {
//                    if (join.getRightItem() instanceof Table) {
//                        Table joinTable = (Table) join.getFromItem();
//                        addConditionToSelect(plainSelect, joinTable);
//                    } else if (children && join.getRightItem() instanceof ParenthesedSelect) {
//                        ParenthesedSelect childSelect = (ParenthesedSelect) join.getFromItem();
//                        if (childSelect != null && childSelect.getSelect() != null) {
//                            System.out.println("childSelect.getSelect().toString()" + childSelect.getSelect().toString());
//                            addConditionToPlainSelect(childSelect.getPlainSelect(), true);
//                        }
//                        //concatSql(childSelect.getSelect().toString(), true);
//                    }
//                }
//            }
//        }
//        return select;
//    }
//
//
//    private static PlainSelect concatSql(String sql, boolean children) throws JSQLParserException {
//        Statement sqlStatement = CCJSqlParserUtil.parse(sql);
//        PlainSelect plainSelect = null;
//        if (sqlStatement instanceof Select) {
//            plainSelect = (PlainSelect) sqlStatement;
//            System.out.println("原始sql:" + plainSelect);
//            addConditionToPlainSelect(plainSelect, children);
//        }
//        return plainSelect;
//    }
//
//    private static PlainSelect concatSql(String sql) throws JSQLParserException {
//        return concatSql(sql, false);
//    }
//
//    private static String getConcatAlias(Table table) {
//        if (table == null)
//            return "";
//        if (table.getAlias() != null) {
//            return getAliasName(table.getAlias()) + POINT;
//        }
//        return table.getName() + POINT;
//    }
//
//
//    private static void addConditionToSelect(PlainSelect plainSelect, Table table) throws JSQLParserException {
//        //FIXME 这里判断table 是否有BELONG_ID
//        // 给当前查询添加 WHERE 条件
//        Expression newCondition = CCJSqlParserUtil.parseCondExpression(getConcatAlias(table) + concat_sql);
//        if (plainSelect.getWhere() != null) {
//            plainSelect.setWhere(new AndExpression(plainSelect.getWhere(), newCondition));
//        } else {
//            plainSelect.setWhere(newCondition);
//        }
//    }
}
