package com.yunji.base.dao;


import com.yunji.base.domain.FeedbackDO;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.params.FeedbackParam;
import com.yunji.common.model.vo.FeedbackExportVO;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.dao
 * @Title: IFeedbackDao
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-30 09:32:07      V1.0        HuaAo       新建类
 */

public interface IFeedbackDao extends IBaseDao<FeedbackDO> {

    List<FeedbackDO> searchList(FeedbackParam param);

    List<FeedbackExportVO> search(FeedbackParam param);

    List<String> searchTableField(FeedbackParam param);
}