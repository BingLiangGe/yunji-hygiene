package com.yunji.cabinet.business;

import com.yunji.cabinet.bo.CabinetSelectQueryBo;
import com.yunji.cabinet.context.engine.CabinetInitData;
import com.yunji.cabinet.device.DeviceAssert;
import com.yunji.cabinet.device.DeviceConvert;
import com.yunji.cabinet.device.DeviceInfoCache;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.cabinet.dto.DeviceBindDTO;
import com.yunji.cabinet.params.DeviceEventParam;
import com.yunji.cabinet.service.impl.BindCodeLogsService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.cabinet.service.impl.DeviceService;
import com.yunji.cabinet.vo.CodeUrlVO;
import com.yunji.cabinet.vo.DeviceEventVO;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.utils.Pair;
import com.yunji.common.utils.RandomUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : peter-zhu
 * @date : 2025/1/14 20:11
 * @description : TODO
 */
@Slf4j
@Component
public class DeviceBusiness {
    @Resource
    BindCodeLogsService bindCodeLogsService;
    @Resource
    ContainerService cabinetService;
    @Resource
    private DeviceService deviceService;
    private static final String URL = "https://hge.lcllq.com?code=";

    /**
     * @param nums 指定数量
     * @Title generateQRCode
     * @Desc 生成指定数量二维码地址
     * @Date 2024-06-07 13:52:05.060
     */
    public List<CodeUrlVO> generateQRCode(int nums) {
        List<CodeUrlVO> list = new ArrayList<>();
        for (int i = 0; i < nums; i++) {
            //放编码规则
            String uuid = RandomUtils.nextCode();
            CodeUrlVO codeUrlVO = new CodeUrlVO(URL + uuid);
            list.add(codeUrlVO);
        }
        return list;
    }

    /**
     * @param dto 绑定参数
     * @Title bindQRCodeChip
     * @Desc 绑定二维码和芯片
     * @Date 2024-06-07 13:56:12.068
     */
    @Transactional(rollbackFor = Exception.class)
    public void bindQRCodeChip(DeviceBindDTO dto) {
        boolean delete = DeviceInfoCache.removeBindMsg(dto.getQrCode());
        if (delete)
            bindCodeLogsService.unbindLog(dto);
        DeviceInfoCache.setBindMsg(new DeviceBindDTO(dto.getQrCode(), dto.getImei(), dto.getSn()));
        bindCodeLogsService.bindLog(dto);
    }

    /**
     * 工厂流程：根据“二维码绑定信息”创建货柜（落库创建）
     *
     * 业务目标：
     * - 使用 bindMsg(qrCode + imei + sn + containerType 等) 初始化并创建一个新的货柜数据
     * - 该方法一般发生在“绑定二维码与芯片信息”之后、“设备激活/在线唤醒”之前或同时
     *
     * 返回值：
     * - true：创建成功（cabinetService.create(...) 返回 true）
     * - false：创建失败（一般为 DAO/save 返回 false 或被业务拦截）
     *
     * 事务说明：
     * - @Transactional 主要对数据库写操作生效（create 会 insert 多张表时更需要事务）
     * - rollbackFor=Exception：任何 Exception 都回滚（包括受检异常）
     *
     * 风险提示（不改逻辑，仅说明）：
     * - 这里只做了“是否已存在”的校验，没有显式加锁；并发情况下仍可能出现重复创建
     * - 最稳的兜底是：数据库层面对 imei、qrCode（或二者组合）加唯一索引
     *
     * @param bindMsg 绑定信息（至少包含：imei、qrCode、sn、containerType）
     * @return boolean 创建是否成功
     * @Title createCabinet
     * @Date 2024-06-08 16:46:09.230
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean createCabinet(DeviceBindDTO bindMsg) {

        // =========================================================
        // Step 1：防重复校验（创建前必须判断是否已经存在同一货柜/设备）
        // ---------------------------------------------------------
        // cabinetService.exist(query)：
        // - 根据查询条件判断是否已存在货柜记录
        //
        // 你这里的查询条件是：
        // - chipImei = bindMsg.getImei()
        // - qrcode   = bindMsg.getQrCode()
        //
        // 也就是说：如果已经存在“同 imei + 同 qrcode”的记录，则不允许再次创建
        //
        // DeviceAssert.isTrue(condition, errorEnum, params...)：
        // - 语义通常是：condition 必须为 true，否则抛异常
        //
        // 这里传入的 condition 是：
        // - !cabinetService.exist(...)  -> “不存在才允许创建”
        //
        // 一旦 exist == true：
        // - condition = false
        // - 抛出 DeviceException/ServiceException（取决于你们 DeviceAssert 的实现）
        // - 错误码：DeviceErrorEnum.CHECKED_212508
        // - 附带参数：bindMsg.getImei()（便于定位哪台设备重复）
        //
        // 风险点：
        // - 如果并发两次同时通过 exist 校验，仍可能重复插入
        // - 最终仍建议 DB 唯一索引兜底（imei 唯一、qrCode 唯一或组合唯一）
        // =========================================================
        DeviceAssert.isTrue(
                !cabinetService.exist(
                        CabinetSelectQueryBo.builder()
                                .chipImei(bindMsg.getImei())
                                .qrcode(bindMsg.getQrCode())
                                .build()
                ),
                DeviceErrorEnum.CHECKED_212508,
                bindMsg.getImei()
        );

        // =========================================================
        // Step 2：初始化货柜创建数据（组装初始化对象）
        // ---------------------------------------------------------
        // CabinetInitData.initByDevice(bindMsg)：
        // - 典型职责：根据 bindMsg 构造创建货柜所需的完整初始化数据结构
        // - 可能包含：
        //   - 货柜主表字段（containerId/类型/状态/创建人/归属等）
        //   - 设备信息字段（chipImei/sn/typeCode 等）
        //   - 默认货道/格子初始化（如：N 个货道，每个货道默认数量=0）
        //   - 默认配置（运营状态、对战状态、价格模板、固件版本等）
        //
        // 这一步属于“把最小输入 bindMsg 扩展成完整可落库数据”
        // =========================================================
        // Step 3：创建货柜（落库）
        // ---------------------------------------------------------
        // cabinetService.create(...)：
        // - 典型会插入多张表：
        //   - container 主表
        //   - container_cell 货道表
        //   - 设备表/关联表
        //   - 其它初始化表（看你们业务）
        //
        // 返回 boolean：
        // - true：创建成功
        // - false：创建失败（或部分失败被内部处理）
        //
        // 因为当前方法有 @Transactional：
        // - 如果 create 内部抛异常，事务回滚
        // - 如果 create 返回 false 但不抛异常，事务不会回滚（要看 create 内部实现）
        // =========================================================
        return cabinetService.create(CabinetInitData.initByDevice(bindMsg));
    }


    public Pair<String, String> getCmdJsonString(Long eventId) {
        DeviceEventDO eventById = deviceService.getEventById(eventId);
        return new Pair<>(eventById.getBeforeCmd(), eventById.getAfterCmd());
    }

    /**
     * @return List<CabinetRecords> 操作日志记录列表
     * @Title search
     * @Date 2024-06-09 22:19:55.952
     */
    public List<DeviceEventVO> list(DeviceEventParam param) {
        List<DeviceEventDO> search = deviceService.search(param);
        return search.stream().map(DeviceConvert::domain2VO).collect(Collectors.toList());
    }
}