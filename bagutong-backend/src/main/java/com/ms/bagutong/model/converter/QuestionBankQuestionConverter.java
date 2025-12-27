package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.QuestionBankQuestion;
import com.ms.bagutong.model.vo.QuestionBankQuestionVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuestionBankQuestionConverter {

    QuestionBankQuestionVO toVo(QuestionBankQuestion questionBankQuestion);

    QuestionBankQuestion toEntity(QuestionBankQuestionVO questionBankQuestionVO);
}
