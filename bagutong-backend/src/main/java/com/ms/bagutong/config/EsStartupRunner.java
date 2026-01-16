package com.ms.bagutong.config;

import com.ms.bagutong.service.EsIndexService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class EsStartupRunner implements CommandLineRunner {

    private final EsIndexService indexService;

    public EsStartupRunner(EsIndexService indexService) {
        this.indexService = indexService;
    }

    @Override
    public void run(String... args) throws Exception {
        indexService.createQuestionIndexIfNotExists();
        indexService.createQuestionBankIndexIfNotExists();
    }
}

