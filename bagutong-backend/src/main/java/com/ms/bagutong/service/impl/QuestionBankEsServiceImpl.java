package com.ms.bagutong.service.impl;


import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.mapper.QuestionBankMapper;
import com.ms.bagutong.model.convert.QuestionBankConvert;
import com.ms.bagutong.model.dto.questionBank.QuestionBankEsQueryRequest;
import com.ms.bagutong.model.entity.QuestionBank;
import com.ms.bagutong.model.entity.QuestionBankDoc;
import com.ms.bagutong.model.entity.QuestionDoc;
import com.ms.bagutong.service.QuestionBankEsService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Service
public class QuestionBankEsServiceImpl implements QuestionBankEsService {

    private static final String INDEX = "question_bank_index";

    private final ElasticsearchClient esClient;

    private final QuestionBankMapper questionBankMapper;

    public QuestionBankEsServiceImpl(ElasticsearchClient esClient, QuestionBankMapper questionBankMapper) {
        this.questionBankMapper = questionBankMapper;
        this.esClient = esClient;
    }

    /* 新增 */
    public void create(QuestionBankDoc doc) throws IOException {
        esClient.index(i -> i
                .index(INDEX)
                .id(doc.getId().toString())
                .document(doc)
        );
    }

    /* 查询 */
    public QuestionBankDoc getById(Long id) throws IOException {
        GetResponse<QuestionBankDoc> response = esClient.get(g -> g
                .index(INDEX)
                .id(id.toString()), QuestionBankDoc.class);

        return response.found() ? response.source() : null;
    }

    /* 修改 */
    public void update(Long id, QuestionBankDoc doc) throws IOException {
        esClient.update(u -> u
                .index(INDEX)
                .id(id.toString())
                .doc(doc), QuestionDoc.class);
    }

    /* 删除 */
    public void delete(Long id) throws IOException {
        esClient.delete(d -> d
                .index(INDEX)
                .id(id.toString()));
    }


    public PageResult<QuestionBankDoc> search(QuestionBankEsQueryRequest questionBankEsQueryRequest) throws IOException {
        // 参数有效性校验
        ThrowUtils.throwIf(questionBankEsQueryRequest.getCurrent() < 1, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(questionBankEsQueryRequest.getPageSize() < 1, ErrorCode.PARAMS_ERROR);
        int pageNumber = questionBankEsQueryRequest.getCurrent();
        int pageSize = questionBankEsQueryRequest.getPageSize();
        int from = (pageNumber - 1) * pageSize;

        SearchResponse<QuestionBankDoc> response = esClient.search(s -> s
                        .index(INDEX)
                        .from(from)
                        .size(pageSize)
                        .query(q -> q
                                .multiMatch(m -> m
                                        .fields("title",  "description")
                                        .query(questionBankEsQueryRequest.getKeyword())
                                )
                        ),
                QuestionBankDoc.class);

        // 获取总记录数
        long totalHits = response.hits().total().value();
        // 计算总页数（向上取整）
        int totalPages = (int) Math.ceil((double) totalHits / pageSize);

        List<QuestionBankDoc> results = response.hits().hits()
                .stream()
                .map(Hit::source)
                .filter(Objects::nonNull)
                .toList();

        return new PageResult<>(results, totalPages, pageNumber, pageSize);
    }


    public void syncAll() throws IOException {
        QueryWrapper<QuestionBank> queryWrapper = new QueryWrapper<>();
        List<QuestionBank> list = questionBankMapper.selectList(queryWrapper);
        for (QuestionBank q : list) {
            QuestionBankDoc doc = QuestionBankConvert.toDoc(q);
            this.create(doc);
        }
    }

}

