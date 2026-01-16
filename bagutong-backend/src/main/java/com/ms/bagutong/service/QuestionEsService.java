package com.ms.bagutong.service;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.model.dto.question.QuestionEsQueryRequest;
import com.ms.bagutong.model.entity.QuestionDoc;

import java.io.IOException;

public interface QuestionEsService {


    /* 新增 */
     void create(QuestionDoc doc) throws IOException;
    /* 查询 */
     QuestionDoc getById(Long id) throws IOException;
    /* 修改 */
     void update(Long id, QuestionDoc doc) throws IOException;

    /* 删除 */
     void delete(Long id) throws IOException;

    /* 搜索 */
    PageResult<QuestionDoc> search(QuestionEsQueryRequest questionEsQueryRequest) throws IOException;


    /* 全量同步 */
     void syncAll() throws IOException;
}

