package com.ms.bagutong.service.impl;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import com.ms.bagutong.service.EsIndexService;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EsIndexServiceImpl implements EsIndexService {

    private static final String questionINDEX = "question_index";

    private static final String questionBankINDEX = "question_bank_index";

    private final ElasticsearchClient esClient;

    public EsIndexServiceImpl(ElasticsearchClient esClient) {
        this.esClient = esClient;
    }

    public void createQuestionIndexIfNotExists() throws IOException {

        boolean exists = esClient.indices()
                .exists(e -> e.index(questionINDEX))
                .value();

        if (exists) {
            return;
        }

        CreateIndexResponse response = esClient.indices().create(c -> c
                .index(questionINDEX)
                .settings(s -> s
                        .analysis(a -> a
                                .analyzer("ik_analyzer", an -> an
                                        .custom(ca -> ca
                                                .tokenizer("ik_max_word")
                                        )
                                )
                        )
                )
                .mappings(m -> m
                        .properties("id", p -> p.long_(l -> l))
                        .properties("title", p -> p.text(t -> t
                                .analyzer("ik_analyzer")
                                .searchAnalyzer("ik_smart")
                        ))
                        .properties("content", p -> p.text(t -> t
                                .analyzer("ik_analyzer")
                                .searchAnalyzer("ik_smart")
                        ))
                        .properties("answer", p -> p.text(t -> t
                                .analyzer("ik_analyzer")
                                .searchAnalyzer("ik_smart")
                        ))
                        .properties("tags", p -> p.keyword(k -> k))
                        .properties("userId", p -> p.long_(l -> l))
                        .properties("viewCount", p -> p.long_(l -> l))
                        .properties("priority", p -> p.integer(i -> i))
                        .properties("source", p -> p.keyword(k -> k))
                        .properties("likeCount", p -> p.long_(l -> l))
                        .properties("editTime", p -> p.date(d -> d))
                        .properties("createTime", p -> p.date(d -> d))
                        .properties("updateTime", p -> p.date(d -> d))
                        .properties("isDelete", p -> p.byte_(b -> b))
                )
        );

        System.out.println("ES question_bank_index created: " + response.acknowledged());
    }

    @Override
    public void createQuestionBankIndexIfNotExists() throws IOException {
        boolean exists = esClient.indices()
                .exists(e -> e.index(questionBankINDEX))
                .value();

        if (exists) {
            return;
        }

        CreateIndexResponse response = esClient.indices().create(c -> c
                .index(questionBankINDEX)
                .settings(s -> s
                        .analysis(a -> a
                                .analyzer("ik_analyzer", an -> an
                                        .custom(ca -> ca
                                                .tokenizer("ik_max_word")
                                        )
                                )
                        )
                )
                .mappings(m -> m
                        .properties("id", p -> p.long_(l -> l))
                        .properties("title", p -> p.text(t -> t
                                .analyzer("ik_analyzer")
                                .searchAnalyzer("ik_smart")
                        ))
                        .properties("description", p -> p.text(t -> t
                                .analyzer("ik_analyzer")
                                .searchAnalyzer("ik_smart")
                        ))
                        .properties("picture",p -> p.text(t -> t
                                .analyzer("ik_analyzer")
                                .searchAnalyzer("ik_smart")
                        ))
                        .properties("userId", p -> p.long_(l -> l))
                        .properties("priority", p -> p.integer(i -> i))
                        .properties("viewCount", p -> p.long_(l -> l))
                        .properties("editTime", p -> p.date(d -> d))
                        .properties("createTime", p -> p.date(d -> d))
                        .properties("updateTime", p -> p.date(d -> d))
                        .properties("isDelete", p -> p.byte_(b -> b))
                        .properties("isPublic", p -> p.byte_(b -> b))
                )
        );

        System.out.println("ES question_index created: " + response.acknowledged());
    }
}

