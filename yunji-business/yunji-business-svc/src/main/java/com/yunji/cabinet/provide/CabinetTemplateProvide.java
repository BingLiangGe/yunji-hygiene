package com.yunji.cabinet.provide;

import com.yunji.base.bo.ChangeBindBO;
import com.yunji.cabinet.service.ICabinetTemplateService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class CabinetTemplateProvide {

    @Resource
    ICabinetTemplateService cabinetTemplateService;


    public void changeAgent(ChangeBindBO bo) {
        cabinetTemplateService.changeAgent(bo);
    }
}
