package com.mpva.user.mapper;

import com.mpva.user.application.dto.BuyerDtos;
import com.mpva.user.domain.aggregate.Buyer;
import com.mpva.user.domain.aggregate.ProfileType;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.UserStatus;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T12:50:49+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Eclipse Adoptium)"
)
@Component
public class BuyerMapperImpl implements BuyerMapper {

    @Override
    public BuyerDtos.BuyerResponse toResponse(Buyer buyer) {
        if ( buyer == null ) {
            return null;
        }

        String email = null;
        String name = null;
        UserStatus status = null;
        ProfileType role = null;
        String id = null;
        Float budget = null;

        email = buyerUserEmail( buyer );
        name = buyerUserName( buyer );
        status = buyerUserStatus( buyer );
        role = buyerUserProfileType( buyer );
        id = buyer.getId();
        budget = buyer.getBudget();

        BuyerDtos.BuyerResponse buyerResponse = new BuyerDtos.BuyerResponse( id, email, name, status, role, budget );

        return buyerResponse;
    }

    private String buyerUserEmail(Buyer buyer) {
        if ( buyer == null ) {
            return null;
        }
        User user = buyer.getUser();
        if ( user == null ) {
            return null;
        }
        String email = user.getEmail();
        if ( email == null ) {
            return null;
        }
        return email;
    }

    private String buyerUserName(Buyer buyer) {
        if ( buyer == null ) {
            return null;
        }
        User user = buyer.getUser();
        if ( user == null ) {
            return null;
        }
        String name = user.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private UserStatus buyerUserStatus(Buyer buyer) {
        if ( buyer == null ) {
            return null;
        }
        User user = buyer.getUser();
        if ( user == null ) {
            return null;
        }
        UserStatus status = user.getStatus();
        if ( status == null ) {
            return null;
        }
        return status;
    }

    private ProfileType buyerUserProfileType(Buyer buyer) {
        if ( buyer == null ) {
            return null;
        }
        User user = buyer.getUser();
        if ( user == null ) {
            return null;
        }
        ProfileType profileType = user.getProfileType();
        if ( profileType == null ) {
            return null;
        }
        return profileType;
    }
}
