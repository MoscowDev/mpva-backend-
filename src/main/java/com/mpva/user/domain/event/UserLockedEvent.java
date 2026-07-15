package com.mpva.user.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class UserLockedEvent extends DomainEvent {

    public UserLockedEvent(String userId) {
        super(userId, "User");
    }
}
