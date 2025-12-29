package com.yunji.common.convert;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunji.common.enums.common.NoticeTypes;
import com.yunji.common.model.domain.NoticeDO;
import com.yunji.common.model.vo.NoticeVO;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class NoticeConvert {

    public static List<NoticeVO> DOToVO(List<NoticeDO> list) {
        log.info("【NoticeConvert】DOToVO 开始，listSize={}", list == null ? 0 : list.size());

        List<NoticeVO> voList = new ArrayList<NoticeVO>();
        for (NoticeDO noticeDO : list) {
            log.info("【NoticeConvert】DOToVO 处理中，noticeId={}, noticeType={}",
                    noticeDO == null ? null : noticeDO.getNoticeId(),
                    noticeDO == null ? null : noticeDO.getNoticeType());

            NoticeVO vo = new NoticeVO();
            vo.setNoticeTitle(NoticeTypes.getTitle(noticeDO.getNoticeType()));

            String json = noticeDO.getNoticeContent();
            log.info("【NoticeConvert】DOToVO 解析 noticeContent，noticeId={}, json={}",
                    noticeDO.getNoticeId(), json);

            vo.setContent(JsonToMap(json));
            voList.add(vo);

            log.info("【NoticeConvert】DOToVO 完成一条，noticeId={}, title={}",
                    noticeDO.getNoticeId(), vo.getNoticeTitle());
        }

        log.info("【NoticeConvert】DOToVO 结束，voListSize={}", voList.size());
        return voList;
    }

    public static void contentToMap(List<NoticeVO> voList) {
        log.info("【NoticeConvert】contentToMap 开始，voListSize={}", voList == null ? 0 : voList.size());

        for (NoticeVO vo : voList) {
            String json = vo.getJsonContent();
            log.info("【NoticeConvert】contentToMap 解析 jsonContent，json={}", json);

            vo.setContent(JsonToMap(json));

            log.info("【NoticeConvert】contentToMap 完成一条，contentNull={}", vo.getContent() == null);
        }

        log.info("【NoticeConvert】contentToMap 结束");
    }

    public static Map<String, Object> JsonToMap(String json) {
        log.info("【NoticeConvert】JsonToMap 开始，json={}", json);

        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> content = null;
        try {
            // 将 JSON 字符串转换为 Map<String, Object>
            content = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});

            log.info("【NoticeConvert】JsonToMap 成功，content={}", content);
        } catch (IOException e) {
            log.error("【NoticeConvert】JsonToMap 失败，json={}", json, e);
        }

        log.info("【NoticeConvert】JsonToMap 结束，contentNull={}", content == null);
        return content;
    }
}
