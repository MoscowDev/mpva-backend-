package com.mpva.user.domain.specification;

import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.shared.domain.Specification;

public class ActiveUserSpecification implements Specification<User> {

    @Override
    public boolean isSatisfiedBy(User user) {
        return user.getStatus() == UserStatus.ACTIVE && !user.isDeleted() && !user.isLocked();
    }
}
