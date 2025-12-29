package com.yunji.system.service;

import com.yunji.common.model.domain.NoticeImeiDO;
import com.yunji.system.dao.INoticeImeiDao;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class NoticeImeiService {

    @Resource
    private INoticeImeiDao noticeImeiDao;

    public List<NoticeImeiDO> selectNoConsume() {
        return noticeImeiDao.selectNoConsume();
    }

    public void consumeNotice() {
        noticeImeiDao.consumeNotice();
    }

    public void noticeImei(String imei, Integer code) {
        NoticeImeiDO n = noticeImeiDao.getNoticeImei(imei, code);
        if (n == null)
            noticeImeiDao.save(new NoticeImeiDO(imei, code, 0));
    }
}
