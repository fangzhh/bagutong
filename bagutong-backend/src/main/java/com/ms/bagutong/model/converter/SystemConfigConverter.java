package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.SystemConfig;
import com.ms.bagutong.model.vo.SystemConfigVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SystemConfigConverter {

    SystemConfigVO toVo(SystemConfig systemConfig);

    SystemConfig toEntity(SystemConfigVO systemConfigVO);
}
