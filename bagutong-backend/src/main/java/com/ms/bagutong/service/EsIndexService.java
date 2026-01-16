package com.ms.bagutong.service;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;

public interface EsIndexService {

    public void createQuestionIndexIfNotExists() throws IOException;

    public void createQuestionBankIndexIfNotExists() throws IOException;
}

