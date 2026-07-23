package com.mpva.property.mapper;

import com.mpva.property.application.dto.PropertyDtos;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.property.domain.aggregate.PropertyType;
import com.mpva.property.domain.entity.PropertyDocument;
import com.mpva.property.domain.valueobject.PropertyLocation;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-23T12:50:50+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Eclipse Adoptium)"
)
@Component
public class PropertyMapperImpl implements PropertyMapper {

    @Override
    public PropertyDtos.PropertyResponse toResponse(Property property) {
        if ( property == null ) {
            return null;
        }

        String streetAddress = null;
        String city = null;
        String localGovernmentArea = null;
        String state = null;
        List<PropertyDtos.DocumentResponse> documents = null;
        boolean isExternal = false;
        String id = null;
        String ownerId = null;
        String title = null;
        String description = null;
        PropertyType propertyType = null;
        PropertyStatus status = null;
        BigDecimal estimatedValue = null;
        Integer bedrooms = null;
        Integer bathrooms = null;
        Integer yearBuilt = null;
        String verificationReference = null;
        Integer trustScore = null;
        Instant createdAt = null;
        Instant updatedAt = null;

        streetAddress = propertyLocationStreetAddress( property );
        city = propertyLocationCity( property );
        localGovernmentArea = propertyLocationLocalGovernmentArea( property );
        state = propertyLocationState( property );
        documents = propertyDocumentListToDocumentResponseList( property.getDocuments() );
        isExternal = property.isExternal();
        id = property.getId();
        ownerId = property.getOwnerId();
        title = property.getTitle();
        description = property.getDescription();
        propertyType = property.getPropertyType();
        status = property.getStatus();
        estimatedValue = property.getEstimatedValue();
        bedrooms = property.getBedrooms();
        bathrooms = property.getBathrooms();
        yearBuilt = property.getYearBuilt();
        verificationReference = property.getVerificationReference();
        trustScore = property.getTrustScore();
        createdAt = property.getCreatedAt();
        updatedAt = property.getUpdatedAt();

        PropertyDtos.PropertyResponse propertyResponse = new PropertyDtos.PropertyResponse( id, ownerId, title, description, propertyType, status, streetAddress, city, localGovernmentArea, state, estimatedValue, bedrooms, bathrooms, yearBuilt, verificationReference, trustScore, documents, createdAt, updatedAt, isExternal );

        return propertyResponse;
    }

    @Override
    public PropertyDtos.DocumentResponse toDocumentResponse(PropertyDocument document) {
        if ( document == null ) {
            return null;
        }

        String documentType = null;
        String id = null;
        String documentName = null;
        String contentType = null;
        Long fileSizeBytes = null;
        boolean verified = false;
        Instant createdAt = null;

        if ( document.getDocumentType() != null ) {
            documentType = document.getDocumentType().name();
        }
        id = document.getId();
        documentName = document.getDocumentName();
        contentType = document.getContentType();
        fileSizeBytes = document.getFileSizeBytes();
        verified = document.isVerified();
        createdAt = document.getCreatedAt();

        PropertyDtos.DocumentResponse documentResponse = new PropertyDtos.DocumentResponse( id, documentType, documentName, contentType, fileSizeBytes, verified, createdAt );

        return documentResponse;
    }

    private String propertyLocationStreetAddress(Property property) {
        if ( property == null ) {
            return null;
        }
        PropertyLocation location = property.getLocation();
        if ( location == null ) {
            return null;
        }
        String streetAddress = location.getStreetAddress();
        if ( streetAddress == null ) {
            return null;
        }
        return streetAddress;
    }

    private String propertyLocationCity(Property property) {
        if ( property == null ) {
            return null;
        }
        PropertyLocation location = property.getLocation();
        if ( location == null ) {
            return null;
        }
        String city = location.getCity();
        if ( city == null ) {
            return null;
        }
        return city;
    }

    private String propertyLocationLocalGovernmentArea(Property property) {
        if ( property == null ) {
            return null;
        }
        PropertyLocation location = property.getLocation();
        if ( location == null ) {
            return null;
        }
        String localGovernmentArea = location.getLocalGovernmentArea();
        if ( localGovernmentArea == null ) {
            return null;
        }
        return localGovernmentArea;
    }

    private String propertyLocationState(Property property) {
        if ( property == null ) {
            return null;
        }
        PropertyLocation location = property.getLocation();
        if ( location == null ) {
            return null;
        }
        String state = location.getState();
        if ( state == null ) {
            return null;
        }
        return state;
    }

    protected List<PropertyDtos.DocumentResponse> propertyDocumentListToDocumentResponseList(List<PropertyDocument> list) {
        if ( list == null ) {
            return null;
        }

        List<PropertyDtos.DocumentResponse> list1 = new ArrayList<PropertyDtos.DocumentResponse>( list.size() );
        for ( PropertyDocument propertyDocument : list ) {
            list1.add( toDocumentResponse( propertyDocument ) );
        }

        return list1;
    }
}
