package com.ratewatch.mapper;

import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.dto.request.CreatePolicyRequest;
import com.ratewatch.dto.request.UpdatePolicyRequest;
import com.ratewatch.dto.response.PolicyResponse;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PolicyMapper {

    PolicyResponse toResponse(RateLimitPolicy entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    RateLimitPolicy toEntity(CreatePolicyRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget RateLimitPolicy entity, UpdatePolicyRequest request);
}
