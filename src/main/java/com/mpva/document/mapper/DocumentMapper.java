package com.mpva.document.mapper;

import com.mpva.document.application.dto.DocumentDtos;
import com.mpva.document.domain.entity.Document;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DocumentMapper {
    DocumentDtos.DocumentResponse toResponse(Document document);
    Document toEntity(DocumentDtos.CreateDocumentRequest request);
}
