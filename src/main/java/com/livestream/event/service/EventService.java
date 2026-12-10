package com.livestream.event.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.livestream.event.dto.request.EventCompleteRequest;
import com.livestream.event.dto.request.EventCreateRequest;
import com.livestream.event.dto.request.EventUpdateRequest;
import com.livestream.event.dto.response.EventParticipationResponse;
import com.livestream.event.dto.response.EventResponse;
import com.livestream.event.entity.Event;
import com.livestream.event.entity.EventParticipation;
import com.livestream.user.entity.Users;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.event.mapper.EventMapper;
import com.livestream.event.repository.EventParticipationRepository;
import com.livestream.event.repository.EventRepository;
import com.livestream.user.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EventService {
    EventRepository eventRepository;
    EventParticipationRepository participationRepository;
    UserRepository userRepository;
    EventMapper eventMapper;

    public Page<EventResponse> listEvents(Pageable pageable) {
        return eventRepository.findAll(pageable).map(eventMapper::toEventResponse);
    }

    public EventResponse createEvent(EventCreateRequest request) {
        validateTime(request.getStartAt(), request.getEndAt());
        Event event = Event.builder()
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .bannerUrl(request.getBannerUrl())
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .maxParticipants(request.getMaxParticipants())
                .currentParticipants(0)
                .publishedAt(LocalDateTime.now())
                .rules(request.getRules())
                .prizeSummary(request.getPrizeSummary())
                .build();
        return eventMapper.toEventResponse(eventRepository.save(event));
    }

    public EventResponse updateEvent(int id, EventUpdateRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.EVENT_NOT_FOUND));

        validateTime(event.getStartAt(), event.getEndAt());
        eventMapper.updateEventFromRequest(event, request);
        return eventMapper.toEventResponse(eventRepository.save(event));
    }

    public void deleteEvent(int id) {
        if (!eventRepository.existsById(id)) {
            throw new AppException(ErrorCode.EVENT_NOT_FOUND);
        }
        eventRepository.deleteById(id);
    }

    public EventParticipationResponse joinEvent(int eventId) {
        Users user = getCurrentUser();
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new AppException(ErrorCode.EVENT_NOT_FOUND));

        var existing = participationRepository.findByEventIdAndUserId(event.getId(), user.getId());
        if (existing.isPresent()) {
            throw new AppException(ErrorCode.ALREADY_JOINED_EVENT);
        }

        // Check max participants limit
        if (event.getMaxParticipants() != null && event.getCurrentParticipants() >= event.getMaxParticipants()) {
            throw new AppException(ErrorCode.EVENT_FULL);
        }

        EventParticipation part = participationRepository.save(EventParticipation.builder()
                .event(event)
                .user(user)
                .status("JOINED")
                .joinedAt(LocalDateTime.now())
                .build());

        // Increment current participants count
        event.setCurrentParticipants(event.getCurrentParticipants() != null ? event.getCurrentParticipants() + 1 : 1);
        eventRepository.save(event);

        return eventMapper.toParticipationResponse(part);
    }

    public EventParticipationResponse completeEvent(int eventId, EventCompleteRequest request) {
        Users user = getCurrentUser();
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new AppException(ErrorCode.EVENT_NOT_FOUND));

        EventParticipation part = participationRepository.findByEventIdAndUserId(event.getId(), user.getId())
                .orElseThrow(() -> new AppException(ErrorCode.EVENT_NOT_FOUND));

        part.setStatus("COMPLETED");
        part.setScore(request.getScore());
        part.setResult(request.getResult());
        part.setCompletedAt(LocalDateTime.now());
        return eventMapper.toParticipationResponse(participationRepository.save(part));
    }

    private Users getCurrentUser() {
        var context = SecurityContextHolder.getContext();
        String username = context.getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    private void validateTime(LocalDateTime start, LocalDateTime end) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new AppException(ErrorCode.INVALID);
        }
    }
}
