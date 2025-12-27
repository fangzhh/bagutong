package com.ms.bagutong.model.converter;

import com.ms.bagutong.model.entity.User;
import com.ms.bagutong.model.vo.LoginUserVO;
import com.ms.bagutong.model.vo.UserVO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/**
 * User Converter
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserConverter {

    UserVO toVo(User user);
    
    LoginUserVO toLoginUserVo(User user);

    User toEntity(UserVO userVO);
}
