package com.livestream.support.mapper;

import com.livestream.support.dto.response.SupportTicketResponse;
import com.livestream.support.entity.SupportTicket;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SupportTicketMapper {
    SupportTicketResponse toSupportTicketResponse(SupportTicket ticket);
}
