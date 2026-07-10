package com.mpva.user.domain.event;

import com.mpva.security.Role;
import com.mpva.shared.domain.DomainEvent;

public class UserRoleChangedEvent extends DomainEvent {

    private final Role role;
    private final boolean assigned;

    public UserRoleChangedEvent(String userId, Role role, boolean assigned) {
        super(userId, "User");
        this.role = role;
        this.assigned = assigned;
    }

    public Role getRole() { return role; }
    public boolean isAssigned() { return assigned; }
}
