package com.yunji.system.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.NoticeUserDO;
import com.yunji.common.model.params.NoticeParams;
import com.yunji.common.model.vo.NoticeBadgeStatsVO;
import com.yunji.common.model.vo.NoticeUnreadCountVO;
import com.yunji.common.model.vo.NoticeVO;
import javafx.util.Pair;

import java.util.List;
import java.util.Map;

/**
 * 通知-用户关联 DAO（t_notice_user）
 * 功能：列表查询、未读统计、按类型/按ID置已读、读取JSON内容等
 */
public interface INoticeUserDao extends IBaseDao<NoticeUserDO> {

    /* ===== 兼容旧方法（不区分类型） ===== */

    /** 将某用户维度下的所有消息置为已读（幂等） */
    void allRead(Pair<String, Long> param);

    /** 统计某用户维度下的未读总数（不区分类型） */
    Integer countUnread(Pair<String, Long> param);

    /** 分页查询消息列表（可带标题/内容/时间等过滤；返回 NoticeVO） */
    List<NoticeVO> getPageList(NoticeParams params);

    /* ===== 新增能力（仅白名单三类等类型过滤） ===== */

    /** 统计：指定类型集合的未读总数（需 join 通知主表按 notice_type 过滤） */
    Integer countUnreadByTypes(Pair<String, Long> param, List<Integer> types);

    /** 分组统计：按类型统计未读数量（返回 map<noticeType, count>） */
    Map<Integer, Integer> unreadGroupByType(Pair<String, Long> param, List<Integer> types);

    /** 一键已读：将指定类型集合的消息全部置为已读（幂等） */
    void allReadByTypes(Pair<String, Long> param, List<Integer> noticeType);

    /** 批量已读：按 noticeUserId 集合置已读（列表页“本页已读”场景） */
    void readByIds(List<Long> ids);

    /** 读取一条消息的 JSON 内容（按 noticeUserId，需 join 通知主表） */
    Map<String, Object> getJsonContentByNoticeUserId(Long noticeUserId);


    // INoticeUserDao.java
    Integer countUnreadSimple(Pair<String, Long> param);


    /** 列表（显式别名 noticeUserId/readStatus/noticeId/jsonContent） */
    List<NoticeVO> getPageListExt(NoticeParams params);

    /** 本页未读置已读 */
    int batchMarkReadByIds(List<Long> ids);

    /** 每种类型的未读数 */
    List<NoticeUnreadCountVO> countUnreadGroupByType(Long userId, String userType);

    /** 主键取 NoticeUserDO */
    NoticeUserDO getById(Long id);

    /** 通过 noticeUserId 联查一条完整记录（用于详情） */
    NoticeVO getOneByNoticeUserId(Long noticeUserId);


    long countForListExt(NoticeParams params);


    NoticeBadgeStatsVO countUnreadBuckets(NoticeParams params);

}
