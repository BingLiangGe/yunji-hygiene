package com.yunji.web.app.system;

import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.Lists;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.NoticeTypes;
import com.yunji.common.model.params.NoticeParams;
import com.yunji.common.model.params.NoticeReadIdsParam;
import com.yunji.common.model.vo.NoticeListStatsResp;
import com.yunji.common.model.vo.NoticeVO;
import com.yunji.common.model.vo.UnreadSummaryVO;
import com.yunji.system.service.NoticeService;
import com.yunji.system.service.NoticeUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Api(tags = "移动端-通知管理")
@RestController
@RequestMapping("/gateway/notice")
public class AppNoticeController {

    @Resource
    NoticeService noticeService;

    @Resource
    NoticeUserService noticeUserService;

    @ApiOperation("通知列表")
    @GetMapping("/noticeList")
    public Response<List<NoticeVO>> noticeList(NoticeParams params) {
        PageMethod.startPage(params.getPageNum(), params.getPageSize());
        params.setIgnoreNoticeTypes(Lists.newArrayList(NoticeTypes.CHANGE_PRICE.getCode(),NoticeTypes.STOCK_WARM.getCode()));
        return ResponseHelper.successWithPage(noticeUserService.pageList(params));
    }

    @ApiOperation("通知详情")
    @GetMapping("/getInfo/{id}")
    public Response<Map<String, Object>> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(noticeService.getInfo(id));
    }

    @GetMapping("/unread")
    @ApiOperation("获取未读消息个数")
    public Response<Integer> unread() {
        return ResponseHelper.success(noticeUserService.countUnread());
       // return ResponseHelper.success(0);
    }

//    @ApiOperation("获取通知统计数量（排除特定类型）")
//    @GetMapping("/unread")
//    public Response<Integer> getNoticeCount(NoticeParams params) {
//        // 获取统计数量，排除特定类型
//        params.setIgnoreNoticeTypes(Lists.newArrayList(NoticeTypes.CHANGE_PRICE.getCode(),NoticeTypes.STOCK_WARM.getCode()));
//        int count = noticeService.getCountExcludingTypes(params);
//        return ResponseHelper.success(count);
//    }

    /**
     * 当前员工消息全部可读
     *
     * @return
     */
    @PutMapping("/read")
    @ApiOperation("一键已读")
    public Response<String> read() {
        noticeUserService.allRead();
        return ResponseHelper.success("阅读成功");
    }

//    /** 打开通知并置为已读（按 noticeUserId）——使用 requestParam 方式 */
//    @ApiOperation("打开通知并置为已读（按 noticeUserId）")
//    @GetMapping("/open")
//    public Response<Map<String, Object>> openAndRead(@RequestParam("noticeUserId") Long noticeUserId) {
//        return ResponseHelper.success(noticeUserService.openAndRead(noticeUserId));
//    }

//    @GetMapping("/unread/summary")
//    @ApiOperation("获取未读汇总（总数 + 分类型计数）")
//    public Response<UnreadSummaryVO> unreadSummary() {
//        return ResponseHelper.success(noticeUserService.unreadSummary());
//    }

    @PostMapping("/readAllOrType")
    @ApiOperation("一键已读（全部或按分类）")
    public Response<String> markReadByNoticeType(
            @RequestParam(value = "noticeType", required = false) List<Integer> noticeType) {
        noticeUserService.allReadByTypes(noticeType);
        return ResponseHelper.success("阅读成功");
    }

    @ApiOperation("通知列表V2（点开页即已读：返回列表+红点+各类型未读条数等）")
    @GetMapping("/noticeListOpen")
    public Response<NoticeListStatsResp> noticeListOpen(NoticeParams params) {
        PageMethod.startPage(params.getPageNum(), params.getPageSize());
        params.setIgnoreNoticeTypes(Lists.newArrayList(NoticeTypes.CHANGE_PRICE.getCode(),NoticeTypes.STOCK_WARM.getCode()));
        return ResponseHelper.success(noticeUserService.listWithStatsAndMarkOnOpen(params));
    }

//    @ApiOperation("通知详情（单条也按方案计算红点；默认点开即已读）")
//    @GetMapping("/item/{noticeUserId}")
//    public Response<NoticeVO> item(@PathVariable Long noticeUserIdo,
//                                   @RequestParam(value = "markRead", defaultValue = "true") boolean markRead) {
//        return ResponseHelper.success(noticeUserService.getItem(noticeUserIdo, markRead));
//    }
}



