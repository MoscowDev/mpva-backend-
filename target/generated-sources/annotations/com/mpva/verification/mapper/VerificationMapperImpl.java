package com.mpva.verification.mapper;

import com.mpva.verification.application.dto.VerificationDtos;
import com.mpva.verification.domain.aggregate.RequestStatus;
import com.mpva.verification.domain.aggregate.VerificationPriority;
import com.mpva.verification.domain.aggregate.VerificationRequest;
import com.mpva.verification.domain.entity.VerificationTimeline;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:43+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class VerificationMapperImpl implements VerificationMapper {

    @Override
    public VerificationDtos.VerificationResponse toResponse(VerificationRequest request) {
        if ( request == null ) {
            return null;
        }

        String id = null;
        String reference = null;
        String propertyId = null;
        String ownerId = null;
        String buyerId = null;
        RequestStatus status = null;
        Float trustScore = null;
        VerificationPriority priority = null;
        String assignedOfficerId = null;
        Instant assignedAt = null;
        Instant dueDate = null;
        Instant completedAt = null;
        String outcomeNotes = null;
        String failureReason = null;
        boolean surveyCompleted = false;
        boolean legalReviewCompleted = false;
        boolean registryCheckCompleted = false;
        int escalationCount = 0;
        List<VerificationDtos.TimelineEntry> timeline = null;
        Instant createdAt = null;

        id = request.getId();
        reference = request.getReference();
        propertyId = request.getPropertyId();
        ownerId = request.getOwnerId();
        buyerId = request.getBuyerId();
        status = request.getStatus();
        trustScore = request.getTrustScore();
        priority = request.getPriority();
        assignedOfficerId = request.getAssignedOfficerId();
        assignedAt = request.getAssignedAt();
        dueDate = request.getDueDate();
        completedAt = request.getCompletedAt();
        outcomeNotes = request.getOutcomeNotes();
        failureReason = request.getFailureReason();
        surveyCompleted = request.isSurveyCompleted();
        legalReviewCompleted = request.isLegalReviewCompleted();
        registryCheckCompleted = request.isRegistryCheckCompleted();
        escalationCount = request.getEscalationCount();
        timeline = verificationTimelineListToTimelineEntryList( request.getTimeline() );
        createdAt = request.getCreatedAt();

        VerificationDtos.VerificationResponse verificationResponse = new VerificationDtos.VerificationResponse( id, reference, propertyId, ownerId, buyerId, status, trustScore, priority, assignedOfficerId, assignedAt, dueDate, completedAt, outcomeNotes, failureReason, surveyCompleted, legalReviewCompleted, registryCheckCompleted, escalationCount, timeline, createdAt );

        return verificationResponse;
    }

    @Override
    public VerificationDtos.TimelineEntry toTimelineEntry(VerificationTimeline timeline) {
        if ( timeline == null ) {
            return null;
        }

        String id = null;
        String actorId = null;
        String actorName = null;
        String notes = null;
        Instant occurredAt = null;

        id = timeline.getId();
        actorId = timeline.getActorId();
        actorName = timeline.getActorName();
        notes = timeline.getNotes();
        occurredAt = timeline.getOccurredAt();

        String status = timeline.getStatus().name();

        VerificationDtos.TimelineEntry timelineEntry = new VerificationDtos.TimelineEntry( id, status, actorId, actorName, notes, occurredAt );

        return timelineEntry;
    }

    protected List<VerificationDtos.TimelineEntry> verificationTimelineListToTimelineEntryList(List<VerificationTimeline> list) {
        if ( list == null ) {
            return null;
        }

        List<VerificationDtos.TimelineEntry> list1 = new ArrayList<VerificationDtos.TimelineEntry>( list.size() );
        for ( VerificationTimeline verificationTimeline : list ) {
            list1.add( toTimelineEntry( verificationTimeline ) );
        }

        return list1;
    }
}
