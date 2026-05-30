package com.businessassistant.services

import com.businessassistant.data.repositories.MeetingRepository
import com.businessassistant.domain.models.Meeting

class MeetingService(private val meetingRepository: MeetingRepository) {

    suspend fun getAllMeetings(userId: Int, date: String? = null, from: String? = null, to: String? = null): List<Meeting> {
        return meetingRepository.findAllByUser(userId, date, from, to)
    }

    suspend fun getMeetingById(id: Int, userId: Int): Meeting {
        val meeting = meetingRepository.findById(id) ?: throw NotFoundException("Meeting with id $id not found")
        if (meeting.userId != userId) throw ForbiddenException("You do not have access to this meeting")
        return meeting
    }

    suspend fun createMeeting(
        userId: Int,
        clientId: Int? = null,
        title: String,
        description: String? = null,
        startTime: String,
        endTime: String? = null
    ): Meeting {
        if (title.isBlank()) throw ValidationException("Title cannot be blank")
        if (startTime.isBlank()) throw ValidationException("Start time cannot be blank")
        return meetingRepository.create(userId, clientId, title, description, startTime, endTime)
    }

    suspend fun updateMeeting(
        id: Int,
        userId: Int,
        title: String? = null,
        description: String? = null,
        clientId: Int? = null,
        startTime: String? = null,
        endTime: String? = null
    ): Meeting {
        val meeting = meetingRepository.findById(id) ?: throw NotFoundException("Meeting with id $id not found")
        if (meeting.userId != userId) throw ForbiddenException("You do not have access to this meeting")
        return meetingRepository.update(id, title, description, clientId, startTime, endTime)
            ?: throw NotFoundException("Meeting with id $id not found")
    }

    suspend fun deleteMeeting(id: Int, userId: Int) {
        val meeting = meetingRepository.findById(id) ?: throw NotFoundException("Meeting with id $id not found")
        if (meeting.userId != userId) throw ForbiddenException("You do not have access to this meeting")
        meetingRepository.delete(id)
    }
}
