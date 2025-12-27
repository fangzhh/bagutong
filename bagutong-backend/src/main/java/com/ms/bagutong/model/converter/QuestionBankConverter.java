package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.vo.QuestionBankVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuestionBankConverter {

    QuestionBankVO toVo(QuestionBank questionBank);

    QuestionBank toEntity(QuestionBankVO questionBankVO);
}
