package com.mpva.user.mapper;

import com.mpva.user.application.dto.BuyerDtos;
import com.mpva.user.domain.aggregate.Buyer;
import com.mpva.user.domain.aggregate.UserRole;
import com.mpva.user.domain.aggregate.UserStatus;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class BuyerMapperImpl implements BuyerMapper {

    @Override
    public BuyerDtos.BuyerResponse toResponse(Buyer buyer) {
        if ( buyer == null ) {
            return null;
        }

        String id = null;
        String email = null;
        String name = null;
        UserStatus status = null;
        UserRole role = null;
        Float budget = null;

        id = buyer.getId();
        email = buyer.getEmail();
        name = buyer.getName();
        status = buyer.getStatus();
        role = buyer.getRole();
        budget = buyer.getBudget();

        BuyerDtos.BuyerResponse buyerResponse = new BuyerDtos.BuyerResponse( id, email, name, status, role, budget );

        return buyerResponse;
    }
}
