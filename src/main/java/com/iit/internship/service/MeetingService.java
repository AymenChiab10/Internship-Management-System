package com.iit.internship.service;

import com.iit.internship.dto.request.MeetingRequestDto;
import com.iit.internship.dto.response.MeetingResponseDto;

import java.util.List;

public interface MeetingService {

    List<MeetingResponseDto> findByInternship(Long internshipId);

    MeetingResponseDto create(Long internshipId, MeetingRequestDto dto);

    MeetingResponseDto update(Long meetingId, MeetingRequestDto dto);

    void delete(Long meetingId);
}

