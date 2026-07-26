package com.ratewatch.mapper;

import com.ratewatch.domain.entity.BlockedClient;
import com.ratewatch.dto.response.BlockedClientResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BlockedClientMapper {
    BlockedClientResponse toResponse(BlockedClient entity);
}
