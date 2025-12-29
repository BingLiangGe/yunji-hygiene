package com.yunji.system.dao.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.page.PageMethod;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.BaseDaoImpl;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.framework.MybatisPlusHelper;
import com.yunji.common.model.domain.NoticeDO;
import com.yunji.common.model.domain.NoticeUserDO;
import com.yunji.common.model.params.NoticeBiz;
import com.yunji.common.model.params.NoticeParams;
import com.yunji.common.model.vo.NoticeBadgeStatsVO;
import com.yunji.common.model.vo.NoticeUnreadCountVO;
import com.yunji.common.model.vo.NoticeVO;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.dao.INoticeUserDao;
import com.yunji.system.mapper.INoticeUserMapper;
import javafx.util.Pair;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class NoticeUserDaoImpl extends BaseDaoImpl<INoticeUserMapper, NoticeUserDO> implements INoticeUserDao {


    @Override
    @DataScope
    public List<NoticeVO> getPageList(NoticeParams params) {
        MPJLambdaWrapper<NoticeUserDO> wrapper = new MPJLambdaWrapper<>();
        MPJLambdaWrapper<NoticeUserDO> mpj = wrapper.select(NoticeDO::getNoticeType).select(NoticeDO::getMessageType)
                .select(NoticeDO::getNoticeTitle).selectAs(NoticeDO::getNoticeContent, "jsonContent")
                .selectAll(NoticeUserDO.class).innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getUserId, params.getUserId())
                .eq(NoticeUserDO::getUserType, params.getUserType())
                .apply(BeanUtils.isNotNull(params.getNoticeContent()), MybatisPlusHelper.jsonPathLike
                        (NoticeDO::getNoticeContent, "$.noticeContent", params.getNoticeContent()))
                .like(BeanUtils.isNotNull(params.getNoticeTitle()), NoticeDO::getNoticeTitle, params.getNoticeTitle())
                .eq(BeanUtils.isNotNull(params.getMessageType()), NoticeDO::getMessageType, params.getMessageType())
                .notIn(BeanUtils.isNotNull(params.getIgnoreNoticeTypes()), NoticeDO::getNoticeType, params.getIgnoreNoticeTypes())
                .in(BeanUtils.isNotNull(params.getNoticeType()), NoticeDO::getNoticeType, params.getNoticeType())
                .ge(BeanUtils.isNotNull(params.getStartTime()), NoticeUserDO::getCreateTime, params.getStartTime())
                .le(BeanUtils.isNotNull(params.getEndTime()), NoticeUserDO::getCreateTime, params.getEndTime())
                .orderByDesc(NoticeUserDO::getCreateTime);
        return selectJoinList(NoticeVO.class, mpj);
    }



    // 关键点：types == null -> 不加 in()，即“全部类型”；非空 -> 按 in() 过滤
    @Override
    public void allReadByTypes(Pair<String, Long> param, List<Integer> types) {
        MPJLambdaWrapper<NoticeUserDO> w = new MPJLambdaWrapper<>();
        w.select(NoticeUserDO::getId)
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getUserType, param.getKey())
                .eq(NoticeUserDO::getUserId,  param.getValue())
                .eq(NoticeUserDO::getReadStatus, LogicCode.NO); // 只挑未读

        if (types != null && !types.isEmpty()) {
            w.in(NoticeDO::getNoticeType, types);
        }

        List<Long> ids = selectJoinList(NoticeUserDO.class, w)
                .stream().map(NoticeUserDO::getId).collect(java.util.stream.Collectors.toList());
        if (ids == null || ids.isEmpty()) return;

        final int batchSize = 1000;
        java.util.Date now = new java.util.Date();
        for (int i = 0; i < ids.size(); i += batchSize) {
            List<Long> sub = ids.subList(i, Math.min(i + batchSize, ids.size()));
            update(new LambdaUpdateWrapper<NoticeUserDO>()
                    .set(NoticeUserDO::getReadStatus, LogicCode.YES)
                    .set(NoticeUserDO::getReadTime,  now)
                    .in(NoticeUserDO::getId, sub));
        }
    }

    @Override
    public void readByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        update(new LambdaUpdateWrapper<NoticeUserDO>()
                .set(NoticeUserDO::getReadStatus, LogicCode.YES)
                .in(NoticeUserDO::getId, ids));
    }

    @Override
    public Map<String, Object> getJsonContentByNoticeUserId(Long noticeUserId) {
        MPJLambdaWrapper<NoticeUserDO> w = new MPJLambdaWrapper<>();
        w.selectAs(NoticeDO::getNoticeContent, "jsonContent")
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getId, noticeUserId)
                .last("LIMIT 1");
        List<Map<String, Object>> rows = selectJoinMaps(w);
        if (rows == null || rows.isEmpty()) return Collections.emptyMap();

        Object json = rows.get(0).get("jsonContent");
        return com.yunji.common.convert.NoticeConvert.JsonToMap(String.valueOf(json));
    }



    @Override
    public void allRead(Pair<String, Long> param) {
        update(new LambdaUpdateWrapper<NoticeUserDO>()
                .set(NoticeUserDO::getReadStatus, LogicCode.YES)
                .eq(NoticeUserDO::getUserType, param.getKey())
                .eq(NoticeUserDO::getUserId, param.getValue()));
    }

    @Override
    public Integer countUnread(Pair<String, Long> param) {
        // 使用 MPJLambdaWrapper 进行关联查询和过滤
        MPJLambdaWrapper<NoticeUserDO> w = new MPJLambdaWrapper<>();
        // 构建关联查询的条件
        w.innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)  // 关联 NoticeDO 和 NoticeUserDO
                .eq(NoticeUserDO::getReadStatus, LogicCode.NO)  // 只查询未读消息
                .eq(NoticeUserDO::getUserType, param.getKey())  // 过滤指定用户类型
                .eq(NoticeUserDO::getUserId, param.getValue())  // 过滤指定用户ID
                .notIn(NoticeDO::getNoticeType,  2,3);// 只查询价格变动和仓库预警通知));
        // 执行查询并返回未读消息的数量
        return selectJoinList(NoticeVO.class, w).size();  // 返回符合条件的未读消息的数量
    }

    @Override
    public Integer countUnreadByTypes(Pair<String, Long> param, List<Integer> types) {
        // 传入 types 中若含 2/3，统计时一律剔除
        List<Integer> filtered = (types == null) ? Collections.emptyList()
                : types.stream().filter(t -> !NoticeBiz.EXCLUDED_FROM_STATS.contains(t)).collect(Collectors.toList());
        if (filtered.isEmpty()) return 0;

        MPJLambdaWrapper<NoticeUserDO> w = new MPJLambdaWrapper<>();
        w.select(NoticeUserDO::getId)
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getReadStatus, LogicCode.NO)
                .eq(NoticeUserDO::getUserType, param.getKey())
                .eq(NoticeUserDO::getUserId, param.getValue())
                .in(NoticeDO::getNoticeType, filtered);
        return selectJoinCount(w).intValue();
    }

    @Override
    public Map<Integer, Integer> unreadGroupByType(Pair<String, Long> param, List<Integer> types) {
        MPJLambdaWrapper<NoticeUserDO> w = new MPJLambdaWrapper<>();
        w.selectAs(NoticeDO::getNoticeType, "noticeType")
                .select("COUNT(1) AS cnt")
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getReadStatus, LogicCode.NO)
                .eq(NoticeUserDO::getUserType, param.getKey())
                .eq(NoticeUserDO::getUserId, param.getValue());

        // 若调用方未限定 types => 统计“全部类型但排除 2/3”
        if (types == null || types.isEmpty()) {
            w.notIn(NoticeDO::getNoticeType, NoticeBiz.EXCLUDED_FROM_STATS);
        } else {
            // 若限定了 types，也要把 2/3 过滤掉
            List<Integer> filtered = types.stream()
                    .filter(t -> !NoticeBiz.EXCLUDED_FROM_STATS.contains(t))
                    .collect(Collectors.toList());
            if (filtered.isEmpty()) return Collections.emptyMap();
            w.in(NoticeDO::getNoticeType, filtered);
        }

        w.groupBy(NoticeDO::getNoticeType);

        List<Map<String, Object>> rows = selectJoinMaps(w);
        Map<Integer, Integer> map = new LinkedHashMap<>();
        for (Map<String, Object> r : rows) {
            Integer type = ((Number) r.get("noticeType")).intValue();
            int cnt = ((Number) r.get("cnt")).intValue();
            map.put(type, cnt);
        }
        return map;
    }

    // NoticeUserDaoImpl.java
    @Override
    public Integer countUnreadSimple(Pair<String, Long> param) {
        return lambdaQuery()
                .eq(NoticeUserDO::getUserType, param.getKey())
                .eq(NoticeUserDO::getUserId,   param.getValue())
                .eq(NoticeUserDO::getReadStatus, LogicCode.NO) // 0=未读
                .eq(NoticeUserDO::getStatus,     0)            // 仅可查看
                .count()
                .intValue();
    }

//    @Override
//    @DataScope
//    public List<NoticeVO> getPageListExt(NoticeParams params) {
//        MPJLambdaWrapper<NoticeUserDO> mpj = new MPJLambdaWrapper<NoticeUserDO>()
//                // Notice
//                .select(NoticeDO::getNoticeId) // -> VO.noticeId
//                .select(NoticeDO::getNoticeType)
//                .select(NoticeDO::getMessageType)
//                .select(NoticeDO::getNoticeTitle)
//                .selectAs(NoticeDO::getNoticeContent, "jsonContent")
//                // NoticeUser（显式别名）
//                .selectAs(NoticeUserDO::getId, "noticeUserId")
//                .select(NoticeUserDO::getReadStatus)
//                .select(NoticeUserDO::getCreateTime)
//                // Join
//                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
//                // 条件（与你现有一致）
//                .eq(NoticeUserDO::getUserId, params.getUserId())
//                .eq(NoticeUserDO::getUserType, params.getUserType())
//                .apply(BeanUtils.isNotNull(params.getNoticeContent()),
//                        MybatisPlusHelper.jsonPathLike(NoticeDO::getNoticeContent, "$.noticeContent", params.getNoticeContent()))
//                .like(BeanUtils.isNotNull(params.getNoticeTitle()), NoticeDO::getNoticeTitle, params.getNoticeTitle())
//                .eq(BeanUtils.isNotNull(params.getMessageType()), NoticeDO::getMessageType, params.getMessageType())
//                .notIn(BeanUtils.isNotNull(params.getIgnoreNoticeTypes()), NoticeDO::getNoticeType, params.getIgnoreNoticeTypes())
//                .in(BeanUtils.isNotNull(params.getNoticeType()), NoticeDO::getNoticeType, params.getNoticeType())
//                .ge(BeanUtils.isNotNull(params.getStartTime()), NoticeUserDO::getCreateTime, params.getStartTime())
//                .le(BeanUtils.isNotNull(params.getEndTime()), NoticeUserDO::getCreateTime, params.getEndTime())
//                .orderByDesc(NoticeUserDO::getCreateTime);
//
//        return selectJoinList(NoticeVO.class, mpj);
//    }

    @Override
    public int batchMarkReadByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) return 0;
        LambdaUpdateWrapper<NoticeUserDO> uw = Wrappers.<NoticeUserDO>lambdaUpdate()
                .in(NoticeUserDO::getId, ids)
                .eq(NoticeUserDO::getReadStatus, 0)
                .set(NoticeUserDO::getReadStatus, 1);
        uw.setSql("read_time = NOW()");
        return baseMapper.update(null, uw);
    }

    @Override
    public List<NoticeUnreadCountVO> countUnreadGroupByType(Long userId, String userType) {
        MPJLambdaWrapper<NoticeUserDO> mpj = new MPJLambdaWrapper<NoticeUserDO>()
                .selectAs(NoticeDO::getNoticeType, "noticeType")
                .select("COUNT(1) AS unreadCount")
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getUserId, userId)
                .eq(NoticeUserDO::getUserType, userType)
                .eq(NoticeUserDO::getReadStatus, 0)
                .groupBy(NoticeDO::getNoticeType);

        return selectJoinList(NoticeUnreadCountVO.class, mpj);
    }

    @Override
    public NoticeUserDO getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public NoticeVO getOneByNoticeUserId(Long noticeUserId) {
        MPJLambdaWrapper<NoticeUserDO> mpj = new MPJLambdaWrapper<NoticeUserDO>()
                .select(NoticeDO::getNoticeId)
                .select(NoticeDO::getNoticeType)
                .select(NoticeDO::getMessageType)
                .select(NoticeDO::getNoticeTitle)
                .selectAs(NoticeDO::getNoticeContent, "jsonContent")
                .selectAs(NoticeUserDO::getId, "noticeUserId")
                .select(NoticeUserDO::getReadStatus)
                .select(NoticeUserDO::getCreateTime)
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getId, noticeUserId)
                .last("LIMIT 1");
        List<NoticeVO> list = baseMapper.selectJoinList(NoticeVO.class, mpj);
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

//    @Override
//    @DataScope
//    public List<NoticeVO> getPageListExt(NoticeParams params) {
//        MPJLambdaWrapper<NoticeUserDO> w = baseListWrapper(params)
//                .orderByDesc(NoticeUserDO::getCreateTime);
//        return selectJoinList(NoticeVO.class, w);
//    }

//    @Override
//    public long countForListExt(NoticeParams params) {
//        MPJLambdaWrapper<NoticeUserDO> w = baseListWrapper(params); // 不分页不排序
//        return selectJoinCount(w);
//    }

    private MPJLambdaWrapper<NoticeUserDO> baseListWrapper(NoticeParams params) {
        return new MPJLambdaWrapper<NoticeUserDO>()
                // Notice
                .select(NoticeDO::getNoticeId)
                .select(NoticeDO::getNoticeType)
                .select(NoticeDO::getMessageType)
                .select(NoticeDO::getNoticeTitle)
                .selectAs(NoticeDO::getNoticeContent, "jsonContent")
                // NoticeUser
                .selectAs(NoticeUserDO::getId, "noticeUserId")
                .select(NoticeUserDO::getReadStatus)
                .select(NoticeUserDO::getCreateTime)
                // Join
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                // 条件
                .eq(NoticeUserDO::getUserId, params.getUserId())
                .eq(NoticeUserDO::getUserType, params.getUserType())
                .apply(BeanUtils.isNotNull(params.getNoticeContent()),
                        MybatisPlusHelper.jsonPathLike(NoticeDO::getNoticeContent, "$.noticeContent", params.getNoticeContent()))
                .like(BeanUtils.isNotNull(params.getNoticeTitle()), NoticeDO::getNoticeTitle, params.getNoticeTitle())
                .eq(BeanUtils.isNotNull(params.getMessageType()), NoticeDO::getMessageType, params.getMessageType())
                .notIn(BeanUtils.isNotNull(params.getIgnoreNoticeTypes()), NoticeDO::getNoticeType, params.getIgnoreNoticeTypes())
                .in(BeanUtils.isNotNull(params.getNoticeType()), NoticeDO::getNoticeType, params.getNoticeType())
                .ge(BeanUtils.isNotNull(params.getStartTime()), NoticeUserDO::getCreateTime, params.getStartTime())
                .le(BeanUtils.isNotNull(params.getEndTime()), NoticeUserDO::getCreateTime, params.getEndTime());
    }

    // 仅构造 where/join，不包含任何 select
    private MPJLambdaWrapper<NoticeUserDO> baseWhereWrapper(NoticeParams p) {
        return new MPJLambdaWrapper<NoticeUserDO>()
                .innerJoin(NoticeDO.class, NoticeDO::getNoticeId, NoticeUserDO::getNoticeId)
                .eq(NoticeUserDO::getUserId, p.getUserId())
                .eq(NoticeUserDO::getUserType, p.getUserType())
                .apply(BeanUtils.isNotNull(p.getNoticeContent()),
                        MybatisPlusHelper.jsonPathLike(NoticeDO::getNoticeContent, "$.noticeContent", p.getNoticeContent()))
                .like(BeanUtils.isNotNull(p.getNoticeTitle()), NoticeDO::getNoticeTitle, p.getNoticeTitle())
                .eq(BeanUtils.isNotNull(p.getMessageType()), NoticeDO::getMessageType, p.getMessageType())
                .notIn(BeanUtils.isNotNull(p.getIgnoreNoticeTypes()), NoticeDO::getNoticeType, p.getIgnoreNoticeTypes())
                .in(BeanUtils.isNotNull(p.getNoticeType()), NoticeDO::getNoticeType, p.getNoticeType())
                .ge(BeanUtils.isNotNull(p.getStartTime()), NoticeUserDO::getCreateTime, p.getStartTime())
                .le(BeanUtils.isNotNull(p.getEndTime()), NoticeUserDO::getCreateTime, p.getEndTime());
    }

    // 列表查询：在 where 的基础上再加投影 + 排序
    @Override
    @DataScope
    public List<NoticeVO> getPageListExt(NoticeParams p) {
        MPJLambdaWrapper<NoticeUserDO> w = baseWhereWrapper(p)
                .select(NoticeDO::getNoticeId)
                .select(NoticeDO::getNoticeType)
                .select(NoticeDO::getMessageType)
                .select(NoticeDO::getNoticeTitle)
                .selectAs(NoticeDO::getNoticeContent, "jsonContent")
                .selectAs(NoticeUserDO::getId, "noticeUserId")
                .select(NoticeUserDO::getReadStatus)
                .select(NoticeUserDO::getCreateTime)
                .orderByDesc(NoticeUserDO::getCreateTime);

        return selectJoinList(NoticeVO.class, w);
    }

    // 全量计数：仅选一列（或不加 select 让框架走 COUNT(*)）
    @Override
    @DataScope
    public long countForListExt(NoticeParams p) {
        // 避免被 PageHelper 当前分页上下文影响（可选，但推荐）
        PageMethod.clearPage();

        MPJLambdaWrapper<NoticeUserDO> w = baseWhereWrapper(p);
        // 方案 A：只选一列 => 生成 COUNT(t.id)
        w.select(NoticeUserDO::getId);
        return selectJoinCount(w);

        // 方案 B：如果 MPJ 支持，直接让其生成 COUNT(*)
        // （有些版本只要不设置 select 就会走 COUNT(*)）
        // return selectJoinCount(baseWhereWrapper(p));
    }

    /**
     * 数据库分组 + DAO 聚合：统计三个小红点汇总
     * 与列表同口径：user/userType/未读/时间/ignoreTypes/noticeType(tab展开)
     */
    @Override
    @DataScope
    public NoticeBadgeStatsVO countUnreadBuckets(NoticeParams p) {

        // 构造查询条件，确保是未读消息
        MPJLambdaWrapper<NoticeUserDO> w = baseWhereWrapper(p)
                .eq(NoticeUserDO::getReadStatus, LogicCode.NO)  // 仅未读
                // 分组投影：按照noticeType分组，统计每种类型的未读消息数量

                .eq(NoticeUserDO::getUserId, p.getUserId())  // 用户ID
                .eq(NoticeUserDO::getUserType, p.getUserType())  // 用户类型
                .selectAs(NoticeDO::getNoticeType, "noticeType")
                .select("COUNT(1) AS cnt")
                .groupBy(NoticeDO::getNoticeType);

        // 执行查询，不分页，查询所有符合条件的记录
        List<Map<String, Object>> rows = selectJoinMaps(w);

        // 初始化红点统计值
        long stockOutTotal = 0L;  // 类型 0, 5, 6, 8
        long exceptionTotal = 0L; // 类型 4
        long lowPowerTotal  = 0L; // 类型 7

        // 处理查询结果并累计统计
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                int type = ((Number) r.get("noticeType")).intValue();  // 获取消息类型
                long cnt = ((Number) r.get("cnt")).longValue();  // 获取该类型的未读消息数量

                // 根据类型累加对应的总数
                switch (type) {
                    case 4:
                        exceptionTotal += cnt;
                        break;
                    case 7:
                        lowPowerTotal += cnt;
                        break;
                    case 0:
                    case 5:
                    case 6:
                    case 8:
                        stockOutTotal += cnt;
                        break;
                    default:
                        // 其他类型不计入红点统计
                        break;
                }
            }
        }
        // 创建返回对象，并设置统计结果
        NoticeBadgeStatsVO vo = new NoticeBadgeStatsVO();
        vo.setStockOutTotal(stockOutTotal);
        vo.setExceptionTotal(exceptionTotal);
        vo.setLowPowerTotal(lowPowerTotal);

        // 返回统计结果
        return vo;
    }

}
