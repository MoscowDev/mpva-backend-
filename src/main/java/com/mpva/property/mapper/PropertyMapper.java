package com.mpva.property.mapper;

import com.mpva.property.application.dto.PropertyDtos;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.domain.entity.PropertyDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PropertyMapper {

    @Mapping(target = "streetAddress", source = "location.streetAddress")
    @Mapping(target = "city", source = "location.city")
    @Mapping(target = "localGovernmentArea", source = "location.localGovernmentArea")
    @Mapping(target = "state", source = "location.state")
    @Mapping(target = "documents", source = "documents")
    @Mapping(target = "isExternal", source = "external")
    PropertyDtos.PropertyResponse toResponse(Property property);

    @Mapping(target = "documentType", source = "documentType")
    PropertyDtos.DocumentResponse toDocumentResponse(PropertyDocument document);
}
