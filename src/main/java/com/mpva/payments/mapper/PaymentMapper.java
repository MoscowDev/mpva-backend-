package com.mpva.payments.mapper;

import com.mpva.payments.application.dto.PaymentDtos;
import com.mpva.payments.domain.aggregate.Payment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    PaymentDtos.PaymentResponse toResponse(Payment payment);
}
