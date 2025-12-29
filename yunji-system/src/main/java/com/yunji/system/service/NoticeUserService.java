package com.yunji.system.service;

import com.github.pagehelper.page.PageMethod;
import com.yunji.common.convert.NoticeConvert;
import com.yunji.common.enums.common.NoticeTypes;
import com.yunji.common.model.domain.NoticeUserDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.params.NoticeBiz; // 内含 EXCLUDED_FROM_STATS(2,3) / 可保留 ALLOWED_TYPES(7,4,5)
import com.yunji.common.model.params.NoticeParams;
import com.yunji.common.model.vo.*;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.context.SystemContext;
import com.yunji.system.dao.INoticeUserDao;
import com.yunji.system.dao.impl.NoticeUserDaoImpl;
import javafx.util.Pair;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class NoticeUserService {

    @Resource
    private INoticeUserDao noticeUserDao;
    @Autowired
    private NoticeUserDaoImpl noticeUserDaoImpl;

    private static final Map<Integer, String> NOTICE_TYPE_TO_CN = new HashMap<>();

    static {
        NOTICE_TYPE_TO_CN.put(0, "补货");
        NOTICE_TYPE_TO_CN.put(1, "售卖");
        NOTICE_TYPE_TO_CN.put(2, "改价");
        NOTICE_TYPE_TO_CN.put(3, "预警");
        NOTICE_TYPE_TO_CN.put(4, "设备异常");
        NOTICE_TYPE_TO_CN.put(5, "无货");
        NOTICE_TYPE_TO_CN.put(6, "缺货");
        NOTICE_TYPE_TO_CN.put(7, "低电");
        NOTICE_TYPE_TO_CN.put(8, "超时");
    }


    public void saveBatch(ArrayList<NoticeUserDO> list) {
        noticeUserDao.saveBatch(list);
    }

    public void allRead() {
        LoginInfo user = SystemContext.getUser();
        noticeUserDao.allRead(new Pair<>(user.getUserType(), user.getUserId()));
    }

    public Integer countUnread() {
        LoginInfo user = SystemContext.getUser();
        Pair<String, Long> key = resolveReceiverKey(user);
        log.info("[unread消息条数] userType={}, resolvedKey=({}, {}), staff={}, agent={}, site={}, master={}, userId={}, parentId={}",
                user.getUserType(), key.getKey(), key.getValue(),
                user.isStaff(), user.isAgent(), user.isSiteOrStaff(), user.isMaster(),
                user.getUserId(), user.getParentId());
        return noticeUserDao.countUnread(key);
    }

    /**
     * 未读汇总：按类型分组统计（口径：排除 2/3，其余类型全部统计）
     */
    public UnreadSummaryVO unreadSummary() {
        LoginInfo user = SystemContext.getUser();
        List<Integer> statsTypes = allTypesExclude(NoticeBiz.EXCLUDED_FROM_STATS);

        Map<Integer, Integer> byType = noticeUserDao.unreadGroupByType(
                new Pair<>(user.getUserType(), user.getUserId()),
                statsTypes
        );
        int total = byType.values().stream().mapToInt(Integer::intValue).sum();

        UnreadSummaryVO vo = new UnreadSummaryVO();
        vo.setTotal(total);
        vo.setByType(byType);
        return vo;
    }
    /**
     * 一键已读：不传 noticeType => 全部已读；
     * 传入 0 => 扩展为 0,5,6,8；
     * 传入 2/4/7 => 仅对应类型；
     * 其它类型 => 原样；
     * 支持列表传入，最终做并集去重。
     */
    // Service
    @Transactional(rollbackFor = Exception.class)
    public void allReadByTypes(List<Integer> noticeType) {
        LoginInfo user = SystemContext.getUser();

        // 1) 先依据业务规则把入参展开成目标类型集合：
        //    - null/空：返回 null -> DAO 视为“全部类型”
        //    - 非空：做 union + 去重 + 规则映射（0 -> 0/5/6/8；1/4/7 -> 自身；其它按原样）
        List<Integer> targetTypes = expandNoticeTypesForRead(noticeType);

        // 2) 若 targetTypes 非 null 但为空，代表“没有可更新的类型”，直接返回，避免误把“空=全部”
        if (targetTypes != null && targetTypes.isEmpty()) {
            return;
        }
        // 3) 下发 DAO：null=全部；非空=按集合过滤
        noticeUserDao.allReadByTypes(
                new Pair<>(user.getUserType(), user.getUserId()),
                targetTypes
        );
    }

    /** 规则展开：返回 null 表示“全部类型”；返回空列表表示“无可更新类型（直接不做）” */
    private List<Integer> expandNoticeTypesForRead(List<Integer> noticeType) {
        // 不传或空 => 全部已读
        if (noticeType == null || noticeType.isEmpty()) {
            return null;
        }

        // 允许的合法类型（来自枚举）
        Set<Integer> valid = Arrays.stream(NoticeTypes.values())
                .map(NoticeTypes::getCode)
                .collect(java.util.stream.Collectors.toSet());

        LinkedHashSet<Integer> set = new LinkedHashSet<>();
        for (Integer t : noticeType) {
            if (t == null) continue;
            switch (t) {
                case 0:
                    // 0-补货提醒：包含 0/5/6/8
                    set.add(0);
                    set.add(5);
                    set.add(6);
                    set.add(8);
                    break;
                case 1: // 1-售卖提醒：仅 1
                case 2: // 2-定价提醒：仅 2
                case 4: // 4-设备异常：仅 4
                case 7: // 7-低电提醒：仅 7
                    set.add(t);
                    break;
                default:
                    // 其它类型按原样
                    set.add(t);
            }
        }

        // 过滤掉不存在于枚举的脏值
        set.retainAll(valid);

        // 注意：返回空列表代表“无匹配类型”，调用方需避免把“空=全部”
        return new ArrayList<>(set);
    }

    /** 批量已读（按 noticeUserId 列表） */
    @Transactional(rollbackFor = Exception.class)
    public void readByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        noticeUserDao.readByIds(ids);
    }

    /** 打开详情即已读（按 noticeUserId） */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> openAndRead(Long noticeUserId) {
        Map<String, Object> data = noticeUserDao.getJsonContentByNoticeUserId(noticeUserId);
        noticeUserDao.readByIds(Collections.singletonList(noticeUserId));
        return data;
    }


    public List<NoticeVO> pageList(NoticeParams params) {
        LoginInfo user = SystemContext.getUser();
        BeanUtils.clone(user, params);
        if (user.isStaff()) {
            params.setUserId(user.getUserId());
        } else if (!user.isMaster()) {
            params.setUserId(user.getParentId());
        }
        List<NoticeVO> list = noticeUserDao.getPageList(params);
        NoticeConvert.contentToMap(list);
        return list;
    }

    /* ===================== 辅助方法 ===================== */

    /** 取所有 NoticeTypes 的 code，剔除 excludes */
    private List<Integer> allTypesExclude(List<Integer> excludes) {
        Set<Integer> ex = (excludes == null) ? Collections.emptySet() : new HashSet<>(excludes);
        return Arrays.stream(NoticeTypes.values())
                .map(NoticeTypes::getCode)
                .filter(c -> !ex.contains(c))
                .collect(Collectors.toList());
    }

    /** 兼容：VO 是否存在 redDot 字段（避免未加字段时报错） */
    private boolean hasRedDotField(List<NoticeVO> list) {
        if (list == null || list.isEmpty()) return false;
        try {
            NoticeVO v = list.get(0);
            v.getClass().getDeclaredMethod("setRedDot", Boolean.class);
            return true;
        } catch (Exception ignore) {
            return false;
        }
    }
    // 分类常量保留不变（只用于角标统计）
    private static final Set<Integer> STOCK_OUT = new HashSet<>(Arrays.asList(0,5,6,8));
    private static final int TYPE_EXCEPTION = 4;
    private static final int TYPE_LOW_POWER = 7;

    // 【改动点】单条 redDot：只看是否未读
    private boolean shouldShowRedDot(NoticeVO vo) {
        return Objects.equals(vo.getReadStatus(), 0);
    }

    @Transactional(rollbackFor = Exception.class)
    public NoticeListStatsResp listWithStatsAndMarkOnOpen(NoticeParams params) {
        // 0) 用户上下文
        LoginInfo user = SystemContext.getUser();
        BeanUtils.clone(user, params);

        // 统一映射：当前角色 -> (userType, receiverId)
        Pair<String, Long> rk = resolveReceiverKey(user);
//        log.info("[unread 消息通知] userType={}, resolvedKey=({}, {}), staff={}, agent={}, site={}, master={}, userId={}, parentId={}",
//                user.getUserType(), rk.getKey(), rk.getValue(),
//                user.isStaff(), user.isAgent(), user.isSiteOrStaff(), user.isMaster(),
//                user.getUserId(), user.getParentId());

        // 设置查询参数
        params.setUserType(rk.getKey());
        params.setUserId(rk.getValue());

        // 0.1) 按 tab 选择展开查询类型
        List<Integer> expanded = expandTabTypes(params.getNoticeType());
       // log.info("[查询类型扩展] params.getNoticeType={} -> expanded={}", params.getNoticeType(), expanded);
        params.setNoticeType(expanded); // null 表示不过滤（全量）

        // 1) 拉分页列表
        List<NoticeVO> list = noticeUserDao.getPageListExt(params);
        NoticeConvert.contentToMap(list);

        // 2) 小红点：仅“未读 且 type=5(无货)”标红；收集本页未读 ID 用于落库已读
        List<Long> unreadIds = new ArrayList<>();

        for (NoticeVO vo : list) {
            boolean unread = Objects.equals(vo.getReadStatus(), 0);
            // 使用 Arrays.asList() 来检查是否是 5, 4, 或 7 类型
            boolean isNoCargoType = Arrays.asList(5, 4, 7).contains(vo.getNoticeType());
            vo.setRedDot(unread && isNoCargoType);
            if (unread && vo.getNoticeUserId() != null) unreadIds.add(vo.getNoticeUserId());
        }
        // 3) 点开本页即已读（只影响落库；本次响应里同步 readStatus=1，redDot 按查询时刻已算好，不再改）
        if (!unreadIds.isEmpty()) {
           // log.info("[批量标记已读] 更新未读消息为已读，ID列表: {}", unreadIds);
            noticeUserDao.batchMarkReadByIds(unreadIds);
            // 修改 list 中的每个对象的状态为已读，并同步更新数据库
            for (NoticeVO vo : list) {
                // 这里只是修改内存中已经拉取到的数据
                if (unreadIds.contains(vo.getNoticeUserId())) {
                    vo.setReadStatus(1); // 设置为已读
                    vo.setRedDot(false); // 设置红点为 false
                }
            }
        }

        // 4) 各类型未读汇总（保持你现有逻辑）
        List<NoticeUnreadCountVO> rows = noticeUserDao.countUnreadGroupByType(params.getUserId(), params.getUserType());
        Map<Integer, Long> perType = (rows == null ? Collections.<NoticeUnreadCountVO>emptyList() : rows).stream()
                .collect(Collectors.toMap(NoticeUnreadCountVO::getNoticeType, NoticeUnreadCountVO::getUnreadCount));
          // 添加中文描述和类型ID
        Map<String, Long> perTypeWithCn = new HashMap<>();
        for (Map.Entry<Integer, Long> entry : perType.entrySet()) {
            String typeName = NOTICE_TYPE_TO_CN.get(entry.getKey());
            String displayName = typeName != null ? typeName + "（" + entry.getKey() + "）" : "未知类型";
            perTypeWithCn.put(displayName, entry.getValue());
        }

       // log.info("[未读消息汇总] 各类型未读消息汇总: {}", perTypeWithCn);

        NoticeParams noticeParams = new NoticeParams();
        noticeParams.setUserId(params.getUserId());
        noticeParams.setUserType(params.getUserType());
        // 红点统计
        NoticeBadgeStatsVO buckets = noticeUserDao.countUnreadBuckets(noticeParams);
        long stockOutTotal = Optional.ofNullable(buckets.getStockOutTotal()).orElse(0L);
        long exceptionTotal = Optional.ofNullable(buckets.getExceptionTotal()).orElse(0L);
        long lowPowerTotal = Optional.ofNullable(buckets.getLowPowerTotal()).orElse(0L);

       // log.info("[红点统计] 补货消息: {}, 异常消息: {}, 低电量消息: {}", stockOutTotal, exceptionTotal, lowPowerTotal);

        // 5) “切换选择具体类型”的总条数：用同条件不分页 count（而不是 PageHelper 的当前页 total）
        long globalTotal = noticeUserDao.countForListExt(params);
       // log.info("[全量消息总数] 当前条件下总消息数: {}", globalTotal);

        // 设置响应结果
        NoticeListStatsResp resp = new NoticeListStatsResp();
        resp.setRecords(list);
        resp.setTotal(globalTotal); // 全量匹配条数（包含 tab 展开后的类型集）
        resp.setPageNum(params.getPageNum());
        resp.setPageSize(params.getPageSize());
        resp.setPerType(perTypeWithCn);  // 使用包含中文描述和类型ID的 perType
        resp.setStockOutTotal(stockOutTotal);
        resp.setExceptionTotal(exceptionTotal);
        resp.setLowPowerTotal(lowPowerTotal);
        resp.setStockOutRedDot(stockOutTotal > 0);
        resp.setExceptionRedDot(exceptionTotal > 0);
        resp.setLowPowerRedDot(lowPowerTotal > 0);
        //log.info("[红点统计] 补货消息: {}, 异常消息: {}, 低电量消息: {}", stockOutTotal, exceptionTotal, lowPowerTotal);
        return resp;
    }


    /** Tab 映射：null/空=不过滤；0=>{0,5,6,8}；1/2/4/7=>自身 */
    private List<Integer> expandTabTypes(List<Integer> noticeType) {
        if (noticeType == null || noticeType.isEmpty()) return null; // 不限类型
        Set<Integer> set = new LinkedHashSet<>();
        for (Integer t : noticeType) {
            if (t == null) continue;
            switch (t) {
                case 0: set.addAll(Arrays.asList(0, 5, 6, 8)); break; // 补货族
                case 1:
                case 2:
                case 4:
                case 7:
                    set.add(t); break;
                default:
                    set.add(t); // 其它类型按原值放行
            }
        }
        log.info("[Tab类型扩展] 扩展后的类型集: {}", set);
        return new ArrayList<>(set);
    }


    @Transactional(rollbackFor = Exception.class)
    public NoticeVO getItem(Long noticeUserId, boolean markRead) {
        NoticeVO vo = noticeUserDao.getOneByNoticeUserId(noticeUserId);
        if (vo == null) return null;

        NoticeConvert.contentToMap(java.util.Collections.singletonList(vo));
        vo.setRedDot(shouldShowRedDot(vo)); // 单条也按方案A计算

        if (markRead && Objects.equals(vo.getReadStatus(), 0)) {
            noticeUserDao.batchMarkReadByIds(java.util.Collections.singletonList(noticeUserId));
        }
        return vo;
    }

    /** 统一解析“接收主体键”：
     *  - 员工：userId
     *  - 代理/网点（非 master）：parentId
     *  - master：userId
     *  对应 LoginInfo 的 isStaff()/isAgentOrSite()/isMaster() 判定。
     */
    private Pair<String, Long> resolveReceiverKey(LoginInfo user) {
        String type = user.getUserType();
        Long id;
        if (user.isStaff()) {
            id = ensureNotNull(user.getUserId(), "STAFF 但 userId 为空");
        } else if (!user.isMaster() && user.isAgentOrSite()) {
            id = ensureNotNull(user.getParentId(), "AGENT/SITE 但 parentId 为空（切角色需回填 parentId）");
        } else {
            // master 或 其它场景回退 userId
            id = ensureNotNull(user.getUserId(), "MASTER 但 userId 为空");
        }
        return new Pair<>(type, id);
    }

    private static Long ensureNotNull(Long v, String msg) {
        if (v == null) throw new IllegalStateException(msg);
        return v;
    }
}
