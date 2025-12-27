package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.vo.QuestionVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuestionConverter {

    QuestionVO toVo(Question question);

    Question toEntity(QuestionVO questionVO);
}
