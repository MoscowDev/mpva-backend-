package com.mpva.user.application.service;

import com.mpva.user.application.dto.SellerDtos;

import java.util.List;

public interface SellerService {
    SellerDtos.SellerResponse registerSeller(SellerDtos.CreateSellerRequest request);
    SellerDtos.SellerResponse getSellerById(String id);
    List<SellerDtos.SellerResponse> getAllSellers();
}
