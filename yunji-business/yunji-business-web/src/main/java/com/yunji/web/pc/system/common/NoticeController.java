package com.yunji.web.pc.system.common;

import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.Lists;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.NoticeTypes;
import com.yunji.common.model.params.NoticeParams;
import com.yunji.common.model.vo.NoticeVO;
import com.yunji.system.service.NoticeUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "客户端-消息管理")
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    NoticeUserService noticeUserService;

    @ApiOperation("通知列表")
    @PostMapping("/noticeList")
    public Response<List<NoticeVO>> noticeList(@RequestBody NoticeParams params) {
        PageMethod.startPage(params.getPageNum(), params.getPageSize());
        params.setIgnoreNoticeTypes(Lists.newArrayList(NoticeTypes.SELL_PRODUCT.getCode()));
        return ResponseHelper.successWithPage(noticeUserService.pageList(params));
    }

    /**
     * 获取未读消息个数
     *
     * @return
     */
    @GetMapping("/unread")
    @ApiOperation("获取未读消息个数")
    public Response<Integer> unread() {
        return ResponseHelper.success(noticeUserService.countUnread());
    }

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


}
