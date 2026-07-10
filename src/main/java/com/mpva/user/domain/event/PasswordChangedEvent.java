package com.mpva.user.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class PasswordChangedEvent extends DomainEvent {

    public PasswordChangedEvent(String userId) {
        super(userId, "User");
    }
}
