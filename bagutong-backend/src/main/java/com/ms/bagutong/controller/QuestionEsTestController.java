package com.ms.bagutong.controller;
import com.ms.bagutong.common.PageResult;
import com.ms.bagutong.model.dto.question.QuestionEsQueryRequest;
import com.ms.bagutong.model.entity.QuestionDoc;
import com.ms.bagutong.service.QuestionEsService;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@RestController
@RequestMapping("/es/question")
public class QuestionEsTestController {
    private final QuestionEsService esService;
    public QuestionEsTestController(QuestionEsService esService) {
        this.esService = esService;
    }
    /* 手动同步全表 */
    @PostMapping("/sync/all")
    public String syncAll() throws IOException {
        esService.syncAll();
        return "sync all ok";
    }
    /* 新增 */
    @PostMapping
    public String create(@RequestBody QuestionDoc doc) throws IOException {
        esService.create(doc);
        return "ok";
    }
    /* 查询 */
    @GetMapping("/{id}")
    public QuestionDoc get(@PathVariable Long id) throws IOException {
        return esService.getById(id);
    }
    /* 修改 */
    @PutMapping("/{id}")
    public String update(@PathVariable Long id, @RequestBody QuestionDoc doc) throws IOException {
        esService.update(id, doc);
        return "ok";
    }
    /* 删除 */
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) throws IOException {
        esService.delete(id);
        return "ok";
    }
    /* 搜索 */

    @GetMapping("/search")
    public PageResult<QuestionDoc> search(@RequestParam String keyword,@RequestParam int current,@RequestParam int pageSize) throws IOException {
        QuestionEsQueryRequest questionEsQueryRequest =new QuestionEsQueryRequest();
        questionEsQueryRequest.setKeyword(keyword);
        questionEsQueryRequest.setCurrent(current);
        questionEsQueryRequest.setPageSize(pageSize);
        return esService.search(questionEsQueryRequest);
    }
}
