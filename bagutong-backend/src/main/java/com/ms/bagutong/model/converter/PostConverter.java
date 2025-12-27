package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.Post;
import com.ms.bagutong.model.vo.PostVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PostConverter {

    PostVO toVo(Post post);
    
    Post toEntity(PostVO postVO);
}
