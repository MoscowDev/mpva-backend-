package com.mpva.user.mapper;

import com.mpva.user.application.dto.SellerDtos;
import com.mpva.user.domain.aggregate.ProfileType;
import com.mpva.user.domain.aggregate.Seller;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.UserStatus;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-22T23:41:25+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Eclipse Adoptium)"
)
@Component
public class SellerMapperImpl implements SellerMapper {

    @Override
    public SellerDtos.SellerResponse toResponse(Seller seller) {
        if ( seller == null ) {
            return null;
        }

        String email = null;
        String name = null;
        UserStatus status = null;
        ProfileType role = null;
        String id = null;

        email = sellerUserEmail( seller );
        name = sellerUserName( seller );
        status = sellerUserStatus( seller );
        role = sellerUserProfileType( seller );
        id = seller.getId();

        SellerDtos.SellerResponse sellerResponse = new SellerDtos.SellerResponse( id, email, name, status, role );

        return sellerResponse;
    }

    private String sellerUserEmail(Seller seller) {
        if ( seller == null ) {
            return null;
        }
        User user = seller.getUser();
        if ( user == null ) {
            return null;
        }
        String email = user.getEmail();
        if ( email == null ) {
            return null;
        }
        return email;
    }

    private String sellerUserName(Seller seller) {
        if ( seller == null ) {
            return null;
        }
        User user = seller.getUser();
        if ( user == null ) {
            return null;
        }
        String name = user.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private UserStatus sellerUserStatus(Seller seller) {
        if ( seller == null ) {
            return null;
        }
        User user = seller.getUser();
        if ( user == null ) {
            return null;
        }
        UserStatus status = user.getStatus();
        if ( status == null ) {
            return null;
        }
        return status;
    }

    private ProfileType sellerUserProfileType(Seller seller) {
        if ( seller == null ) {
            return null;
        }
        User user = seller.getUser();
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
