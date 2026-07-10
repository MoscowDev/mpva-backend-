package com.mpva.user.application.service;

import com.mpva.user.application.dto.BuyerDtos;

import java.util.List;

public interface BuyerService {
    BuyerDtos.BuyerResponse registerBuyer(BuyerDtos.CreateBuyerRequest request);
    BuyerDtos.BuyerResponse getBuyerById(String id);
    List<BuyerDtos.BuyerResponse> getAllBuyers();
}
