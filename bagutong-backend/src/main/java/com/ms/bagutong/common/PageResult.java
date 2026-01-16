package com.ms.bagutong.common;
import lombok.Data;
import java.util.List;
@Data
public class PageResult<T> {
    private  List<T> results;
    private  int totalHits;
    private  int pageNumber;
    private  int pageSize;

    public PageResult(List<T> results, int totalHits, int pageNumber, int pageSize) {
        this.results=results;
        this.totalHits=totalHits;
        this.pageNumber=pageNumber;
        this.pageSize=pageSize;
    }

}
