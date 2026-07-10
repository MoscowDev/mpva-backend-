package com.mpva.shared.exception;

public class ResourceNotFoundException extends MpvaException {

    public ResourceNotFoundException(String resourceType, String id) {
        super(resourceType + " not found with id: " + id, "RESOURCE_NOT_FOUND");
    }

    public ResourceNotFoundException(String message) {
        super(message, "RESOURCE_NOT_FOUND");
    }
}
