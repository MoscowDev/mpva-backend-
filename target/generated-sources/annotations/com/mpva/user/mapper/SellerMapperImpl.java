package com.mpva.user.mapper;

import com.mpva.user.application.dto.SellerDtos;
import com.mpva.user.domain.aggregate.Seller;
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
public class SellerMapperImpl implements SellerMapper {

    @Override
    public SellerDtos.SellerResponse toResponse(Seller seller) {
        if ( seller == null ) {
            return null;
        }

        String id = null;
        String email = null;
        String name = null;
        UserStatus status = null;
        UserRole role = null;

        id = seller.getId();
        email = seller.getEmail();
        name = seller.getName();
        status = seller.getStatus();
        role = seller.getRole();

        SellerDtos.SellerResponse sellerResponse = new SellerDtos.SellerResponse( id, email, name, status, role );

        return sellerResponse;
    }
}
