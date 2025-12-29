package com.yunji.aggregate.mapper;

import com.yunji.aggregate.model.dto.analysis.*;
import com.yunji.aggregate.model.dto.base.AllianceCountParam;
import com.yunji.aggregate.model.dto.base.AuditCountParam;
import com.yunji.aggregate.model.dto.base.ProductAgentCountParam;
import com.yunji.aggregate.model.dto.container.CabinetCountDTO;
import com.yunji.aggregate.model.dto.container.FillCargoCountParam;
import com.yunji.aggregate.model.dto.container.FillCargoParam;
import com.yunji.aggregate.model.dto.container.FillCargoTopParam;
import com.yunji.aggregate.model.dto.order.ScanProductParam;
import com.yunji.aggregate.model.vo.analysis.*;
import com.yunji.aggregate.model.vo.product.ScanProductVO;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.utils.Pair;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/20 10:38
 * @description : 所有统计简单的查询  没有xml
 **/
public interface IAnalysisSimpleMapper {
    /*-------------------------------------------基础数据统计------------------------------------------*/
    @DataScope
    @Select("select count(*) from t_site where del_flag=0")
    Integer countSite();

    @DataScope
    @Select("select count(*) from tm_site_location where del_flag=0")
    Integer countLocation();

    @DataScope
    @Select("select count(*) from staff where del_flag=0")
    Integer countStaff();

    @DataScope
    @Select("select cell_status first,count(*) second from t_container where del_flag=0 group by cell_status")
    List<Pair<Integer/*0 无货 1 满货 2 缺货*/, Long>> countContainer();

    @DataScope
    @Select("select count(*) from t_container where del_flag=0 and online_status=#{onlineStatus}")
    Integer countOnline(Integer onlineStatus);

    @DataScope
    @Select("select count(*) from t_container where del_flag=0 and battle_status=0")
    Integer countLowBattleTotal();

    @DataScope
    @Select("select count(*) from t_container where del_flag=0 and runtime_status=0")
    Integer countErrorTotal();

    @DataScope
    @Select({"<script>SELECT DATE_FORMAT(t.pay_time,#{sqlDateFormat}) AS date, IFNULL(SUM(t.actual_amount),0) orderAmount,",
            " IFNULL(count(*),0) AS orderNums,IFNULL(SUM(t.cost_price),0) costPrice, IFNULL(sum( t.actual_amount - t.cost_price),0) grossPrice",
            " FROM t_order t WHERE  t.order_status = 2 AND t.refund = 0",
            "<if test='startTime!= null and endTime!=null'>and t.create_time between #{startTime} AND #{endTime}</if> GROUP BY date</script>"})
    List<SaleTrendVO> countOrderSaleTrend(StatisticsCommonParam param);

    @DataScope
    @Select({"<script>select od.product_name productName, ifnull(sum(od.payable_amount),0) productAmount," +
            " ifnull(count(*),0) productCount  from t_order o,t_order_detail od  where o.order_id=od.order_id ",
            " and o.order_status = 2 and o.pay_time &gt;= #{beginDay} and o.pay_time &lt;= #{closeDay} and o.refund = 0 ",
            " group by od.product_name order by productAmount desc</script>"})
    List<ProductRatioVO> salesOfProducts(@Param("beginDay") LocalDate beginDay, @Param("closeDay") LocalDate closeDay);

    @DataScope
    @Select("<script>SELECT IFNULL(SUM(actual_amount),0) FROM t_order t WHERE t.order_status=2 and t.refund=0 " +
            "<if test='startTime!= null and endTime!=null'>and t.create_time between #{startTime} AND #{endTime}</if></script>")
    BigDecimal countOrderAmount(@Param("startTime") LocalDate startTime, @Param("endTime") LocalDate endTime);

    @DataScope
    @Select("<script>SELECT IFNULL(COUNT(*),0) FROM t_order t  WHERE t.order_status=2 and t.refund=0 " +
            "<if test='startTime!= null and endTime!=null'>and t.create_time between #{startTime} AND #{endTime}</if></script>")
    Integer countOrderNums(@Param("startTime") LocalDate startTime, @Param("endTime") LocalDate endTime);

    @Select({"<script>select DATE_FORMAT(t.create_time, #{param.sqlDateFormat}) time,sum(t.scale_amount) scale_amt",
            " from t_order_scale t where t.user_id=#{userId} and t.account_type=#{accountType}",
            " and t.create_time between #{param.startTime} AND #{param.endTime}",
            " group by time </script>"})
    List<OrderStatisticsGroupVO> orderScaleGroup(@Param("userId") Long userId, @Param("accountType") String accountType,
                                                 @Param("param") StatisticsCommonParam param);

    @DataScope
    @Select({"<script>select DATE_FORMAT(create_time,#{sqlDateFormat}) time,count(*) order_nums from t_order ",
            " where order_status=2 and refund=0 and create_time between #{startTime} AND #{endTime} ",
            " group by time </script>"})
    List<OrderStatisticsGroupVO> orderCountGroup(StatisticsCommonParam param);

    @DataScope
    @Select({"<script>select ${statisticsOrderField} name,count(*) order_nums,round(count(*) * 1.0/sum(count(*)) over(),4)*100 as ratio",
            " from t_order o where o.create_time between #{startTime} and #{endTime} and order_status=2 and refund=0",
            " group by ${statisticsOrderField} order by order_nums desc</script>"})
    List<OrderStatisticsGroupVO> statisticsOrderCount(OrderStatisticsParam param);

    @DataScope(scopeTables = "t_order_scale")// and sc.user_id=#{userId} and sc.account_type=#{accountType}
    @Select({"<script>select sc.account_name name,sum(sc.scale_amount) scale_amt,",
            " round(sum(sc.scale_amount)*1.0/sum(sum(sc.scale_amount)) over (),4)*100 as ratio from t_order_scale sc ",
            " where sc.create_time between #{param.startTime} and #{param.endTime} and sc.account_type='13' ",
            " group by sc.account_name order by scale_amt desc</script>"})
    List<OrderStatisticsGroupVO> statisticsOrderScale(@Param("param") StatisticsCommonParam param);

    //@DataScope(value = {PermissionTypeConstant.DATA_SCOPE_DEPT}) and frozen=1
    @Select({"<script>select IFNULL(SUM(scale_amount),0) from t_order_scale where user_id=#{userId} and account_type = #{accountType} ",
            " <if test='startTime!= null and endTime!=null'>and create_time between #{startTime} AND #{endTime}</if></script>"})
    BigDecimal countOrderEarns(@Param("userId") Long userId, @Param("accountType") String accountType,
                               @Param("startTime") LocalDate startTime, @Param("endTime") LocalDate endTime);

    @DataScope
    @Select("select IFNULL(sum(product_nums),0) from t_order where order_status=2 AND DATE(create_time)=CURDATE()")
    Integer countOrderProductNums();

    /*-------------------------------------------库存统计------------------------------------------*/
    @Select({"<script>SELECT IFNULL(SUM(usable_stock),0) FROM v3_stock_table WHERE del_flag = 0 AND belong_id = #{belongId}</script>"})
    BigDecimal allUsableStock(Long belongId);

    @Select({"<script>SELECT COUNT(*) FROM v3_stock_table WHERE del_flag = 0 AND usable_stock &lt; warm_value AND belong_id = #{belongId}</script>"})
    Integer warnStock(Long belongId);

    @Select({"<script>SELECT IFNULL(COUNT(*),0) FROM v3_discard_ticket WHERE del_flag = 0",
            "<if test='auditStatus != null'>AND audit_status = #{auditStatus}</if>",
            "<if test='belongId != null'>AND (belong_id = #{belongId} OR out_belong_id = #{belongId})</if></script>"})
    Integer countDiscard(AuditCountParam param);

    @Select({"<script>SELECT  IFNULL(COUNT(*),0) FROM s_alliance  WHERE del_flag = 0 ",
            "<if test='memberId != null'> AND  member_id = #{memberId}</if> ",
            "<if test='allianceType != null'> AND  alliance_type = #{allianceType}</if> ",
            "<if test='allianceStatus != null'> AND  alliance_status = #{allianceStatus} </if></script>"})
    Integer countAlliance(AllianceCountParam param);

    @Select({"<script>SELECT IFNULL(COUNT(*),0) FROM  v3_repair_ticket  WHERE del_flag = 0 ",
            "<if test='auditStatus != null'> AND  audit_status = #{auditStatus} </if> ",
            "<if test='belongId != null'>  AND  (belong_id = #{belongId} OR into_belong_id = #{belongId} OR out_belong_id = #{belongId})</if></script>"})
    Integer countRepair(AuditCountParam param);

    @Select({"<script>SELECT IFNULL(COUNT(*),0) FROM v3_stocktake_table WHERE del_flag = 0 ",
            "<if test='auditStatus != null'>AND audit_status = #{auditStatus}</if>",
            "<if test='belongId != null'>AND belong_id = #{belongId}</if></script>"})
    Integer countStockTake(AuditCountParam bo);

    @Select({"<script> SELECT IFNULL(COUNT(*),0) FROM v3_storage_ticket WHERE del_flag = 0",
            " <if test='storageType != null and storageType == 2'>AND business_type NOT IN(3,4,5,8,9,11)</if>",
            " <if test='businessType != null'>AND business_type = #{businessType}</if>",
            " <if test='storageType != null'>AND storage_type = #{storageType}</if>",
            " <if test='storageStatus != null'>AND storage_status = #{storageStatus}</if>",
            " <if test='operateStatus != null'>AND operate_status = #{operateStatus}</if>",
            " <if test='belongId != null'>AND belong_id = #{belongId}</if></script>"})
    Integer countStorageTicket(StorageTicketCountParam param);

    @Select({"<script>SELECT COUNT(1) FROM product_agent pa LEFT JOIN product p ON pa.product_id = p.id ",
            "WHERE pa.del_flag = 0 AND p.del_flag = 0 ",
            "<if test='belongId != null'>AND  belong_id=#{belongId}</if> ",
            "<if test='status != null'> AND  status= #{status}</if></script>"})
    Integer countProduct(ProductAgentCountParam param);

    @Select({"<script>SELECT IFNULL( COUNT( 1 ), 0 ) nums,DATE_FORMAT( start_time, #{sqlDateFormat} ) AS date FROM tl_maintain where del_flag = 0 AND maintain_status = 1" +
            " <if test='staffId != null'> and user_id = #{staffId}  </if> " +
            " <if test='startTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &gt;= DATE_FORMAT(#{startTime}, #{sqlDateFormat}) </if> " +
            " <if test='endTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &lt;= DATE_FORMAT(#{endTime}, #{sqlDateFormat}) </if> " +
            "GROUP BY DATE_FORMAT( start_time, #{sqlDateFormat} ) </script>"})
    List<FillCargoTimeDataVO> fillCargoNums(FillCargoCountParam param);


    @DataScope
    @Select({"<script>SELECT IFNULL( COUNT( 1 ), 0 ) cargoNums,IFNULL( SUM(cargo_nums),0) cargoProductNums FROM tl_maintain WHERE del_flag = 0 AND maintain_status =1" +
            " <if test='staffId != null'> AND user_id = #{staffId} </if> " +
            " <if test='startTime != null'> AND  DATE_FORMAT(start_time,'%Y-%m-%d')  &gt;= DATE_FORMAT(#{startTime} ,'%Y-%m-%d') </if>" +
            " <if test='endTime != null'> AND  DATE_FORMAT(start_time,'%Y-%m-%d')  &lt;=  DATE_FORMAT(#{endTime} ,'%Y-%m-%d') </if></script>"})
    FillCargoMonthVO fillCargoDataByMonth(FillCargoCountParam param);

    @DataScope
    @Select({"<script>select id,agent_name as name from s_agent_user where del_flag=0",
            "<if test='cooperateWay!=null'>and cooperate_way=#{cooperateWay}</if></script>"})
    List<LinkageQueryVO> agentLinkageQuery(LinkageQueryParam param);

    @DataScope
    @Select({"<script>select sit.id,sit.site_name as name from t_site sit,t_agent_site p where p.site_id=sit.id and sit.del_flag=0 ",
            "<if test='siteTypeIds != null and siteTypeIds.length > 0'>",
            "<foreach collection='siteTypeIds' item='siteType' open='AND  sit.site_type IN(' separator=',' close=')'>",
            "#{siteType}</foreach></if>",
            "<if test='agentIds != null and agentIds.length > 0'>",
            "<foreach collection='agentIds' item='agentId' open='AND p.agent_id  IN(' separator=',' close=')'>",
            "#{agentId}</foreach></if>",
            "<if test='scaleType != null'> AND b.scale_type=#{scaleType}</if></script>"})
    List<LinkageQueryVO> siteLinkageQuery(LinkageQueryParam param);

    @DataScope
    @Select({"<script> select location_id as id ,location_name as name from tm_site_location where del_flag=0 ",
            " <if test='siteIds != null and siteIds.length > 0'> and site_id in",
            "<foreach collection='siteIds' item='siteId' open='(' separator=',' close=')'>",
            "#{siteId}</foreach></if>",
            " <if test='agentIds != null and agentIds.length > 0'> and agent_id in",
            "<foreach collection='agentIds' item='agentId' open='(' separator=',' close=')'>",
            "#{agentId}</foreach></if></script>"})
    List<LinkageQueryVO> locationLinkageQuery(LinkageQueryParam param);


    @DataScope
    @Select({"<script> SELECT  online_status , use_status,battle_status FROM t_container",
            "  WHERE del_flag = 0  <if test='belongId != null'>AND belong_id = #{belongId}</if> </script>"})
    List<CabinetCountDTO> getCabinetByBelongId(Long belongId);

    /*-------------------------------------------退款统计------------------------------------------*/
    @DataScope
    @Select("SELECT IFNULL(COUNT(*),0) FROM t_refund rf WHERE rf.apply_status=2 AND DATE(rf.create_time)=CURDATE()")
    Integer countOrderRefund();

    @Select({"<script>SELECT IFNULL(COUNT(*),0) FROM t_refund t ",
            "LEFT JOIN t_order o ON t.order_id = o.order_id ",
            "WHERE 1=1 ",
            "<if test='userId != null'>AND t.user_id= #{userId}</if> ",
            "<if test='applyStatus != null'>AND t.apply_status=#{applyStatus}</if> ",
            "<if test='auditId != null'>AND t.audit_id =#{auditId}</if></script>"})
    Integer countRefund(RefundCountParam param);

    @Select({"<script> SELECT IFNULL(COUNT(1),0)  FROM t_payout WHERE 1=1 ",
            "<if test='belongId != null'> AND  belong_id = #{belongId} </if> ",
            "<if test='applyStatus != null'>  AND  apply_status =  #{applyStatus}</if></script>"})
    Integer countPayout(PayoutCountParam payoutParam);

    @Select({"<script>SELECT IFNULL(count(1),0)  FROM t_site_audit tsa ",
            "WHERE tsa.del_flag = 0  ",
            "<if test='auditStatus != null'>AND tsa.audit_status=#{auditStatus}</if></script>"})
    Integer countSiteAudit(AuditCountParam siteParam);


    // ------------------- 统计扫描 开始  查询条件公用  --------------------
    String SCAN_WHERE_SQL = "<if test='scanUserName != null'> and t.scan_user_name like concat('%',#{scanUserName},'%')</if>" +
            "<if test='containerId!=null'> and c.container_id=#{containerId}</if>" +
            "<if test='containerName != null'> and c.container_name like concat('%',#{containerName},'%')</if>" +
            "<if test='agentName != null'> and au.agent_name like concat('%',#{agentName},'%')</if>" +
            "<if test='siteName != null'> and s.site_name like concat('%',#{siteName},'%')</if>" +
            "<if test='scanCode != null'> and t.scan_code=#{scanCode}</if>" +
            "<if test='scanTimeS != null'> and t.create_time &gt;= #{scanTimeS}</if>" +
            "<if test='scanTimeE != null'> and t.create_time &lt;= #{scanTimeE}</if>" +
            "<if test='scanPhone != null'> and t.scan_phone like concat('%',#{scanPhone},'%')</if>" +
            "<if test='locationName != null'> and ts.location_name like concat('%',#{locationName},'%') </if>";


//
//    @Select({"<script>select t.*,c.container_name,au.agent_name,s.site_name,ts.location_name from tl_ct_container_scan t,t_container c,s_agent_user au,t_site s, tm_site_location ts ",
//            " where t.container_id=c.container_id and c.site_id=s.id and c.agent_id = au.id and ts.location_id = c.location_id ", //and c.del_flag=0
//            SCAN_WHERE_SQL, " ${orderSql}</script>"})
//    List<ScanStatisticsVO> scanStatisticsPage(ScanStatisticsParam param);

    // ------------------- 统计用户扫码记录（MySQL 8.0）--------------------

    // 基础过滤（时间/姓名/电话/扫码码）
    String SCAN_BASE_FILTER = ""
            + "<if test='scanUserName != null and scanUserName != \"\"'> AND t.scan_user_name LIKE CONCAT('%',#{scanUserName},'%') </if>"
            + "<if test='scanCode != null and scanCode != \"\"'> AND t.scan_code = #{scanCode} </if>"
            + "<if test='scanPhone != null and scanPhone != \"\"'> AND t.scan_phone LIKE CONCAT('%',#{scanPhone},'%') </if>"
            + "<if test='scanTimeS != null'> AND t.create_time &gt;= #{scanTimeS} </if>"
            + "<if test='scanTimeE != null'> AND t.create_time &lt;  #{scanTimeE} </if>"; // 注意：Param里已+1天

    // 维度过滤（柜/代理商/网点/点位 + 用户类型）
    String SCAN_DIM_FILTER = ""
            + "<if test='containerId != null'> AND t.container_id = #{containerId} </if>"
            + "<if test='containerName != null and containerName != \"\"'> AND c.container_name LIKE CONCAT('%',#{containerName},'%') </if>"
            + "<if test='agentName != null and agentName != \"\"'> AND au.agent_name LIKE CONCAT('%',#{agentName},'%') </if>"
            + "<if test='siteName != null and siteName != \"\"'> AND s.site_name LIKE CONCAT('%',#{siteName},'%') </if>"
            + "<if test='locationName != null and locationName != \"\"'> AND ts.location_name LIKE CONCAT('%',#{locationName},'%') </if>"
            // 用户类型筛选（0游客 1新用户 2老用户）
            + "<if test='userType != null'>"
            + "  <choose>"
            + "    <when test='userType == 0'>"
            + "      AND (t.scan_user_id = -1 OR t.scan_phone IN (\"\",\"-\"))"
            + "    </when>"
            + "    <when test='userType == 1'>"
            + "      AND (t.scan_user_id &lt;&gt; -1 AND (t.new_user = 1 OR t.rn = 1))"
            + "    </when>"
            + "    <when test='userType == 2'>"
            + "      AND (t.scan_user_id &lt;&gt; -1 AND ((t.new_user = 0 AND t.rn &gt; 1) OR (t.new_user IS NULL AND t.rn &gt; 1)))"
            + "    </when>"
            + "  </choose>"
            + "</if>";

    @Select({
            "<script>",
            "WITH ranked AS (",
            "  SELECT",
            "    t.*,",
            "    m.create_time AS user_create_time,",
            "    ROW_NUMBER() OVER (PARTITION BY t.scan_user_id ORDER BY t.create_time ASC, t.scan_code ASC) AS rn",
            "  FROM tl_ct_container_scan t",
            "  LEFT JOIN member m ON t.scan_user_id = m.id",
            "  WHERE 1 = 1",
            "  <if test='scanUserName != null and scanUserName != \"\"'>",
            "    AND t.scan_user_name LIKE CONCAT('%', #{scanUserName}, '%')",
            "  </if>",
            "  <if test='scanCode != null and scanCode != \"\"'>",
            "    AND t.scan_code = #{scanCode}",
            "  </if>",
            "  <if test='scanPhone != null and scanPhone != \"\"'>",
            "    AND t.scan_phone LIKE CONCAT('%', #{scanPhone}, '%')",
            "  </if>",
            "  <if test='scanTimeS != null'>",
            "    AND t.create_time &gt;= #{scanTimeS}",
            "  </if>",
            "  <if test='scanTimeE != null'>",
            "    AND t.create_time &lt; #{scanTimeE}",
            "  </if>",
            ")",
            "SELECT",
            "  t.scan_code AS scanCode,",
            "  DATE_FORMAT(t.create_time, '%Y-%m-%d %H:%i:%s') AS createTime,",
            "  t.scan_user_id AS scanUserId,",
            "  t.scan_user_name AS scanUserName,",
            "  t.scan_phone AS scanPhone,",
            "  t.container_id AS containerId,",
            "  c.container_name AS containerName,",
            "  au.agent_name AS agentName,",
            "  s.site_name AS siteName,",
            "  ts.location_name AS locationName,",
            "  t.online_status AS onlineStatus,",
            "  t.battle_status AS battleStatus,",
            "  t.infrared_status AS infraredStatus,",
            "  t.runtime_status AS runtimeStatus,",
            "  t.remain_quantity AS remainQuantity,",
            // ★★★ 修复的三个字段开始 ★★★
            "  GREATEST(COALESCE(t.order_times, 0), COALESCE(JSON_LENGTH(t.order_ids), 0)) AS orderTimes,",
            "  GREATEST(COALESCE(t.query_product_times, 0), COALESCE(JSON_LENGTH(t.products), 0)) AS queryProductTimes,",
            "  CASE WHEN t.click_buy = 1 OR COALESCE(JSON_LENGTH(t.order_ids), 0) > 0 THEN 1 ELSE 0 END AS clickBuy,",
            // ★★★ 修复的三个字段结束 ★★★
            "  CASE",
            "    WHEN t.scan_user_id = -1 OR t.scan_phone IN ('','-') THEN 0",
            "    WHEN t.user_create_time IS NOT NULL AND DATEDIFF(CURDATE(), t.user_create_time) &lt;= 5 THEN 1",
            "    ELSE 2",
            "  END AS userType,",
            "  CASE",
            "    WHEN t.scan_user_id = -1 OR t.scan_phone IN ('','-') THEN '游客'",
            "    WHEN t.user_create_time IS NOT NULL AND DATEDIFF(CURDATE(), t.user_create_time) &lt;= 5 THEN '新用户'",
            "    ELSE '老用户'",
            "  END AS userTypeName",
            "FROM ranked t",
            "JOIN t_container c ON t.container_id = c.container_id",
            "JOIN s_agent_user au ON c.agent_id = au.id",
            "JOIN t_site s ON c.site_id = s.id",
            "JOIN tm_site_location ts ON c.location_id = ts.location_id",
            "WHERE 1 = 1",
            "  <if test='containerId != null'>",
            "    AND t.container_id = #{containerId}",
            "  </if>",
            "  <if test='containerName != null and containerName != \"\"'>",
            "    AND c.container_name LIKE CONCAT('%', #{containerName}, '%')",
            "  </if>",
            "  <if test='agentName != null and agentName != \"\"'>",
            "    AND au.agent_name LIKE CONCAT('%', #{agentName}, '%')",
            "  </if>",
            "  <if test='siteName != null and siteName != \"\"'>",
            "    AND s.site_name LIKE CONCAT('%', #{siteName}, '%')",
            "  </if>",
            "  <if test='locationName != null and locationName != \"\"'>",
            "    AND ts.location_name LIKE CONCAT('%', #{locationName}, '%')",
            "  </if>",
            "  <if test='userType != null'>",
            "    <choose>",
            "      <when test='userType == 0'>",
            "        AND (t.scan_user_id = -1 OR t.scan_phone IN ('','-'))",
            "      </when>",
            "      <when test='userType == 1'>",
            "        AND (t.scan_user_id != -1 AND t.user_create_time IS NOT NULL AND DATEDIFF(CURDATE(), t.user_create_time) &lt;= 5)",
            "      </when>",
            "      <when test='userType == 2'>",
            "        AND (t.scan_user_id != -1 AND (t.user_create_time IS NULL OR DATEDIFF(CURDATE(), t.user_create_time) &gt; 5))",
            "      </when>",
            "    </choose>",
            "  </if>",
            "ORDER BY t.create_time DESC",
            "</script>"
    })
    List<ScanStatisticsVO> scanStatisticsPage(ScanStatisticsParam param);



    @Select({"<script>select DATE_FORMAT(t.create_time, #{sqlDateFormat}) as time,count(t.scan_code) scan_times,",
            " sum(t.order_times) order_times,sum(t.query_product_times) query_product_times,sum(t.online_status) online_times",
            " from tl_ct_container_scan t,t_container c,s_agent_user au,t_site s ,tm_site_location ts",
            " where t.container_id=c.container_id and c.site_id=s.id and c.agent_id = au.id and c.del_flag=0 and ts.location_id = c.location_id ",
            SCAN_WHERE_SQL, " group by DATE_FORMAT(t.create_time, #{sqlDateFormat})</script>"})
    List<ScanStatisticsGroupVO> scanStatisticsGroup(ScanStatisticsParam param);

    String SCAN_WHERE_SQL2 = "<if test='containerName != null'> and c.container_name like concat('%',#{containerName},'%')</if>" +
            "<if test='agentName != null'> and au.agent_name like concat('%',#{agentName},'%')</if>" +
            "<if test='siteName != null'> and s.site_name like concat('%',#{siteName},'%')</if>" +
            "<if test='locationName != null'> and ts.location_name like concat('%',#{locationName},'%') </if>";

    @Select({"<script>SELECT c.container_id,c.chip_imei imei,c.container_name,au.agent_name,s.site_name,scan.scan_times,scan.online_times,",
            "o.order_times,scan.query_product_times ,ts.location_name,(scan.scan_times-scan.online_times) offline_times ",
            " FROM t_container c left join s_agent_user au on c.agent_id = au.id left join t_site s on c.site_id = s.id  ",
            " left join (SELECT container_id,count(*) order_times from t_order group by container_id) o on o.container_id=c.container_id ",
            " left join tm_site_location ts on c.location_id = ts.location_id ",
            " left join (SELECT container_id, count(*) scan_times,sum(online_status) online_times,",
            " sum(query_product_times) query_product_times,sum(order_times) order_times ",
            " FROM tl_ct_container_scan where 1=1 ",
            " <if test='scanTimeS != null'> and create_time &gt;= #{scanTimeS}</if>",
            " <if test='scanTimeE != null'> and create_time &lt;= #{scanTimeE}</if>  group by container_id)",
            " scan on scan.container_id = c.container_id WHERE c.del_flag=0 and c.use_status=0 ",
            SCAN_WHERE_SQL2, " ${orderSql}</script>"})
    List<ScanContainerVO> scanContainerPage(ScanStatisticsParam param);

    @Select({"<script>select p.*,sp.query_product_times from product p inner join (select product_id,sum(num) query_product_times",
            " from tl_scan_product where 1=1 <if test='containerId != null'> and container_id=#{containerId}</if>",
            " <if test='scanCode != null'> and scan_code=#{scanCode}</if>",
            " <if test='scanTimeS != null'> and create_time &gt;= #{scanTimeS}</if>",
            " <if test='scanTimeE != null'> and create_time &lt;= #{scanTimeE}</if>",
            " group by product_id) sp on sp.product_id=p.id </script>"})
    List<ScanProductVO> scanProductPage(ScanProductParam param);
    // ------------------- 统计扫描 结束  查询条件公用  --------------------

    @Select({"<script> SELECT ifnull( count(*), 0 ) FROM tm_site_location tm  WHERE tm.del_flag = 0 ",
            " <if test='belongId != null'> AND tm.belong_id = #{belongId} </if>  ",
            "AND EXISTS( SELECT con.container_id FROM t_container con LEFT JOIN ",
            " t_container_cell cc ON con.container_id = cc.container_id ",
            " WHERE con.location_id = tm.location_id AND cc.status IN(0,2) AND con.del_flag = 0 )</script>"})
    @DataScope
    Integer countCargoLocationByBelongId(FillCargoParam param);

    @DataScope
    @Select(" <script>SELECT ifnull(count(1),0) FROM  tl_maintain ma WHERE maintain_status = 1 " +
            " <if test = 'param.userId != null'> and ma.user_id = #{param.userId} and user_type = 12 </if> " +
            " <if test ='status == 0'> and DATE(end_time) = DATE(NOW()) </if> </script>")
    Integer countStaffFillCargoNums(@Param("param") FillCargoParam param, @Param("status") Integer status);

    @DataScope
    @Select(" <script>SELECT sum(cargo_nums) FROM  tl_maintain ma WHERE maintain_status = 1 " +
            " <if test = 'param.userId != null'> and ma.user_id = #{param.userId} and user_type = 12 </if>" +
            " <if test ='status == 0'> and DATE(end_time) = DATE(NOW()) </if> </script>")
    Integer countFillCargoProductNums(@Param("param") FillCargoParam param, @Param("status") Integer status);

    @DataScope
    @Select("select sum(cc.ceiling_quantity-cc.product_quantity) product_nums from t_container c " +
            " left join t_container_cell cc on c.container_id = cc.container_id where c.del_flag=0 and cc.del_flag = 0")
    Integer countUnFillCargoProduct();

    @Select({"<script>SELECT IFNULL( SUM(cargo_nums), 0 ) nums,DATE_FORMAT( start_time, #{sqlDateFormat} ) AS date FROM tl_maintain where del_flag = 0 AND maintain_status =1" +
            " <if test='staffId != null'> and user_id = #{staffId}  </if> " +
            " <if test='startTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &gt;= DATE_FORMAT(#{startTime}, #{sqlDateFormat}) </if> " +
            " <if test='endTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &lt;= DATE_FORMAT(#{endTime}, #{sqlDateFormat}) </if> " +
            "GROUP BY date </script>"})
    List<FillCargoTimeDataVO> fillCargoProductNums(FillCargoCountParam param);

    @DataScope
    @Select(" <script>SELECT IFNULL(count(1),0) nums,IFNULL( SUM(cargo_nums), 0 ) product_nums,DATE_FORMAT( start_time, #{sqlDateFormat} )" +
            " AS date FROM tl_maintain where del_flag = 0 AND maintain_status =1" +
            " <if test='startTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &gt;= DATE_FORMAT(#{startTime}, #{sqlDateFormat}) </if> " +
            " <if test='endTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &lt;= DATE_FORMAT(#{endTime}, #{sqlDateFormat}) </if> " +
            "GROUP BY date </script>")
    List<FillCargoTimeDataVO> fillCargoDataByDay(StatisticsCommonParam param);


    @DataScope
    @Select(" <script>select user_name  name," +
            " <choose>" +
            "   <when test='cargoType == 1'>count(1)</when>" +
            "   <when test='cargoType == 2'>sum(cargo_nums)</when>" +
            "   <otherwise>0</otherwise>" +
            " </choose> nums," +
            "round(" +
            "   (" +
            "     <choose>" +
            "       <when test='cargoType == 1'>count(1)</when>" +
            "       <when test='cargoType == 2'>sum(cargo_nums)</when>" +
            "       <otherwise>0</otherwise>" +
            "     </choose>" +
            "   ) / " +
            "   (" +
            "     <choose>" +
            "       <when test='cargoType == 1'>sum(count(1)) over()</when>" +
            "       <when test='cargoType == 2'>sum(sum(cargo_nums)) over()</when>" +
            "       <otherwise>1</otherwise>" +
            "     </choose>" +
            "   ), 4" +
            ") ratio " +
            " FROM tl_maintain where del_flag = 0 AND maintain_status =1" +
            " <if test='startTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &gt;= DATE_FORMAT(#{startTime}, #{sqlDateFormat}) </if> " +
            " <if test='endTime != null'> and DATE_FORMAT(start_time,#{sqlDateFormat}) &lt;= DATE_FORMAT(#{endTime}, #{sqlDateFormat}) </if> " +
            "group by user_name order by nums desc </script>")
    List<FillCargoTopVO> fillCargoTop(FillCargoTopParam param);

}
