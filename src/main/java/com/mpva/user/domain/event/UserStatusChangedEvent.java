package com.mpva.user.domain.event;

import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.shared.domain.DomainEvent;

public class UserStatusChangedEvent extends DomainEvent {

    private final UserStatus previousStatus;
    private final UserStatus newStatus;

    public UserStatusChangedEvent(String userId, UserStatus previousStatus, UserStatus newStatus) {
        super(userId, "User");
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
    }

    public UserStatus getPreviousStatus() { return previousStatus; }
    public UserStatus getNewStatus() { return newStatus; }
}
