package com.yupi.springbootinit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.controller.QuestionEsTestController;
import com.ms.bagutong.model.dto.question.QuestionEsQueryRequest;
import com.ms.bagutong.model.entity.QuestionDoc;
import com.ms.bagutong.service.QuestionEsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class QuestionEsTestControllerTest {

    private MockMvc mockMvc;

    private QuestionEsService esService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        esService = Mockito.mock(QuestionEsService.class);

        QuestionEsTestController controller =
                new QuestionEsTestController(esService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void testSyncAll() throws Exception {
        mockMvc.perform(post("/es/question/sync/all"))
                .andExpect(status().isOk())
                .andExpect(content().string("sync all ok"));
    }

    @Test
    void testCreate() throws Exception {
        QuestionDoc doc = new QuestionDoc();
        doc.setId(1L);
        doc.setTitle("测试标题");

        mockMvc.perform(post("/es/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doc)))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
    }

    @Test
    void testGet() throws Exception {
        QuestionDoc doc = new QuestionDoc();
        doc.setTitle("测试标题");

        Mockito.when(esService.getById(1L)).thenReturn(doc);

        mockMvc.perform(get("/es/question/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("测试标题"));
    }

    @Test
    void testSearch() throws Exception {
        // 准备测试数据
        QuestionDoc doc = new QuestionDoc();
        doc.setTitle("ES 搜索");


        PageResult<QuestionDoc> pageResult = new PageResult<>(
                List.of(doc) , // data
                1,      // current
                10,     // pageSize
                1      // total

        );
        QuestionEsQueryRequest questionEsQueryRequest=new QuestionEsQueryRequest();
        questionEsQueryRequest.setKeyword("ES");
        questionEsQueryRequest.setCurrent(1);
        questionEsQueryRequest.setPageSize(10);
        // 模拟服务层返回
        Mockito.when(esService.search(questionEsQueryRequest))
                .thenReturn(pageResult);

        // 执行测试
        // 执行测试（传递所有参数）
        mockMvc.perform(get("/es/question/search")
                        .param("keyword", "ES")          // 搜索关键词
                        .param("current", "1")           // 当前页码
                        .param("pageSize", "10"))        // 分页大小

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].title").value("ES 搜索"));
    }
}
