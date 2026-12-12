package com.livestream.call.mapper;

import com.livestream.call.dto.response.CallHistoryResponse;
import com.livestream.call.entity.CallHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CallHistoryMapper {
    @Mapping(target = "callerId", source = "caller.id")
    @Mapping(target = "callerName", source = "caller.name")
    @Mapping(target = "callerAvatar", source = "caller.urlImage")
    @Mapping(target = "calleeId", source = "callee.id")
    @Mapping(target = "calleeName", source = "callee.name")
    @Mapping(target = "calleeAvatar", source = "callee.urlImage")
    @Mapping(target = "participants", ignore = true)
    CallHistoryResponse toResponse(CallHistory entity);
}
