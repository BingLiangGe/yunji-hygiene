package com.yunji.cabinet.context.convert;

import com.yunji.cabinet.bo.ContainerCellPriceBO;
import com.yunji.cabinet.context.engine.generate.CabinetDataCodeGenerate;
import com.yunji.cabinet.domain.*;
import com.yunji.cabinet.vo.MaintainDetailVO;
import com.yunji.cabinet.vo.MaintainVO;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.constant.PrefixConstant;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.cache.ProductBelongCacheDTO;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.product.cache.ProductCache;

import java.util.ArrayList;
import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.engine
 * @Title: MaintainConvert
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-02 10:08:15      V1.0        HuaAo       新建类
 */

public class ContainerOperateConvert {

    public static List<MaintainVO> convertVO(List<MaintainDO> maintainList) {
        List<MaintainVO> voList = new ArrayList<>();
        for (MaintainDO maintain : maintainList) {
            MaintainVO vo = new MaintainVO();
            BeanUtils.clone(maintain, vo);
            voList.add(vo);

        }
        return voList;
    }

    public static List<MaintainDetailVO> convertDetailVO(List<FillCargoInfoDO> infoList) {
        List<MaintainDetailVO> voList = new ArrayList<>();
        for (FillCargoInfoDO maintain : infoList) {
            MaintainDetailVO vo = new MaintainDetailVO();
            BeanUtils.clone(maintain, vo);
            vo.setProductType(ProductCache.getProductTypeName(ProductCache.getProductType(vo.getProductId())));
            vo.setSku(ProductCache.getProduct(vo.getProductId()).getSku());
            voList.add(vo);
        }
        return voList;
    }

    public static TakeDeliveryInfoDO buildTakeDeliveryInfo(ContainerCellPriceBO cellPriceBO) {
        ContainerCell cell = cellPriceBO.getCell();
        ProductBelongCacheDTO product = cellPriceBO.getProductBelong();
        TakeDeliveryInfoDO infoDO = new TakeDeliveryInfoDO();
        infoDO.setProductId(product.getProductDTO().getId());
        infoDO.setProductName(product.getProductDTO().getProductName());
        infoDO.setProductSku(product.getProductDTO().getSku());
        infoDO.setAlbumPics(product.getProductDTO().getAlbumPics());
        infoDO.setPrice(product.getProductDTO().getPrice());
        infoDO.setDiscountPrice(product.getProductDTO().getDiscountPrice());
        infoDO.setTakeNums(cell.getProductQuantity());
        infoDO.setOrdinal(cell.getOrdinal());
        return infoDO;
    }


    public static TakeDeliveryDO buildTakeDeliveryDO(CabinetCacheDTO cabinet) {
        TakeDeliveryDO takeDeliveryDO = new TakeDeliveryDO();
        takeDeliveryDO.setContainerId(cabinet.getContainerId());
        takeDeliveryDO.setContainerName(cabinet.getContainerName());
        takeDeliveryDO.setChipImei(cabinet.getChipImei());
        takeDeliveryDO.setStartTime(TimeUtils.getNowDate());
        takeDeliveryDO.setTakeStatus(LogicCode.YES);
        takeDeliveryDO.setLocationId(cabinet.getLocationId());
        takeDeliveryDO.setTakeCode(CabinetDataCodeGenerate.generateDateCode(PrefixConstant.CABINET_TAKE_DELIVERY));
        return takeDeliveryDO;
    }


}