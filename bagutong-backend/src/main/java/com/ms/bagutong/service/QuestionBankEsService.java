package com.ms.bagutong.service;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.model.dto.questionBank.QuestionBankEsQueryRequest;
import com.ms.bagutong.model.entity.QuestionBankDoc;

import java.io.IOException;

public interface QuestionBankEsService {


    /* 新增 */
     void create(QuestionBankDoc doc) throws IOException;
    /* 查询 */
    QuestionBankDoc getById(Long id) throws IOException;
    /* 修改 */
     void update(Long id, QuestionBankDoc doc) throws IOException;

    /* 删除 */
     void delete(Long id) throws IOException;

    /* 搜索 */
    PageResult<QuestionBankDoc> search(QuestionBankEsQueryRequest questionBankEsQueryRequest) throws IOException;


    /* 全量同步 */
     void syncAll() throws IOException;
}

