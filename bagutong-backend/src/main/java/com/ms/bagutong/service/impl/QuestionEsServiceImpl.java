package com.ms.bagutong.service.impl;


import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ms.bagutong.common.ErrorCode;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.exception.ThrowUtils;
import com.ms.bagutong.mapper.QuestionMapper;
import com.ms.bagutong.model.convert.QuestionConvert;
import com.ms.bagutong.model.dto.question.QuestionEsQueryRequest;
import com.ms.bagutong.model.entity.Question;
import com.ms.bagutong.model.entity.QuestionDoc;
import com.ms.bagutong.service.QuestionEsService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Service
public class QuestionEsServiceImpl implements QuestionEsService {

    private static final String INDEX = "question_index";

    private final ElasticsearchClient esClient;

    private final QuestionMapper questionMapper;

    public QuestionEsServiceImpl(ElasticsearchClient esClient,QuestionMapper questionMapper) {
        this.questionMapper = questionMapper;
        this.esClient = esClient;
    }

    /* 新增 */
    public void create(QuestionDoc doc) throws IOException {
        esClient.index(i -> i
                .index(INDEX)
                .id(doc.getId().toString())
                .document(doc)
        );
    }

    /* 查询 */
    public QuestionDoc getById(Long id) throws IOException {
        GetResponse<QuestionDoc> response = esClient.get(g -> g
                .index(INDEX)
                .id(id.toString()), QuestionDoc.class);

        return response.found() ? response.source() : null;
    }

    /* 修改 */
    public void update(Long id, QuestionDoc doc) throws IOException {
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


    public PageResult<QuestionDoc> search(QuestionEsQueryRequest questionEsQueryRequest) throws IOException {
        // 参数有效性校验
        ThrowUtils.throwIf(questionEsQueryRequest.getCurrent() < 1, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(questionEsQueryRequest.getPageSize() < 1, ErrorCode.PARAMS_ERROR);
        int pageNumber = questionEsQueryRequest.getCurrent();
        int pageSize = questionEsQueryRequest.getPageSize();
        int from = (pageNumber - 1) * pageSize;

        SearchResponse<QuestionDoc> response = esClient.search(s -> s
                        .index(INDEX)
                        .from(from)
                        .size(pageSize)
                        .query(q -> q
                                .multiMatch(m -> m
                                        .fields("title", "content", "answer")
                                        .query(questionEsQueryRequest.getKeyword())
                                )
                        ),
                QuestionDoc.class);

        // 获取总记录数
        int totalHits = (int) response.hits().total().value();

        List<QuestionDoc> results = response.hits().hits()
                .stream()
                .map(Hit::source)
                .filter(Objects::nonNull)
                .toList();

        return new PageResult<>(results, totalHits, pageNumber, pageSize);
    }


    public void syncAll() throws IOException {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        List<Question> list = questionMapper.selectList(queryWrapper);
        for (Question q : list) {
            QuestionDoc doc = QuestionConvert.toDoc(q);
            this.create(doc);
        }
    }

}

