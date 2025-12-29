package com.yunji.hygiene.entity.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class HygieneInfoDTO extends DeviceInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;
}
