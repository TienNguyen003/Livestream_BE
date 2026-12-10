package com.livestream.event.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.livestream.event.dto.request.EventUpdateRequest;
import com.livestream.event.dto.response.EventParticipationResponse;
import com.livestream.event.dto.response.EventResponse;
import com.livestream.event.entity.Event;
import com.livestream.event.entity.EventParticipation;

@Mapper(componentModel = "spring")
public interface EventMapper {
    EventResponse toEventResponse(Event event);

    EventParticipationResponse toParticipationResponse(EventParticipation participation);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEventFromRequest(@MappingTarget Event event, EventUpdateRequest request);
}
