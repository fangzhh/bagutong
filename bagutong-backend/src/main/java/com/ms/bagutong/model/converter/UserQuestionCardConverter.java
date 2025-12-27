package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.UserQuestionCard;
import com.ms.bagutong.model.vo.UserQuestionCardVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserQuestionCardConverter {

    UserQuestionCardVO toVo(UserQuestionCard userQuestionCard);

    UserQuestionCard toEntity(UserQuestionCardVO userQuestionCardVO);
}
