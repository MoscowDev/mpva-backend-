package com.mpva.user.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class UserRegisteredEvent extends DomainEvent {

    private final String email;
    private final String fullName;

    public UserRegisteredEvent(String userId, String email, String fullName) {
        super(userId, "User");
        this.email = email;
        this.fullName = fullName;
    }

    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
}
