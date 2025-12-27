package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.UserLearningSettings;
import com.ms.bagutong.model.vo.UserLearningSettingsVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserLearningSettingsConverter {

    UserLearningSettingsVO toVo(UserLearningSettings userLearningSettings);

    UserLearningSettings toEntity(UserLearningSettingsVO userLearningSettingsVO);
}
