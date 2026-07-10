package com.mpva.user.application.service;

import com.mpva.user.application.dto.SellerDtos;
import com.mpva.user.domain.aggregate.Seller;
import com.mpva.user.infrastructure.persistence.SellerRepository;
import com.mpva.user.mapper.SellerMapper;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.DuplicateResourceException;
import com.mpva.shared.exception.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellerRepository;
    private final SellerMapper sellerMapper;
    private final PasswordEncoder passwordEncoder;
    private final DomainEventPublisher eventPublisher;

    public SellerServiceImpl(SellerRepository sellerRepository,
                             SellerMapper sellerMapper,
                             PasswordEncoder passwordEncoder,
                             DomainEventPublisher eventPublisher) {
        this.sellerRepository = sellerRepository;
        this.sellerMapper = sellerMapper;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public SellerDtos.SellerResponse registerSeller(SellerDtos.CreateSellerRequest request) {
        String encodedPassword = passwordEncoder.encode(request.password());
        Seller seller = Seller.create(
                request.email(),
                request.name(),
                encodedPassword
        );
        seller = sellerRepository.save(seller);
        eventPublisher.publishAll(seller);
        return sellerMapper.toResponse(seller);
    }

    @Override
    @Transactional(readOnly = true)
    public SellerDtos.SellerResponse getSellerById(String id) {
        Seller seller = sellerRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seller", id));
        return sellerMapper.toResponse(seller);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SellerDtos.SellerResponse> getAllSellers() {
        return sellerRepository.findAll().stream()
                .filter(s -> !s.isDeleted())
                .map(sellerMapper::toResponse)
                .collect(Collectors.toList());
    }
}
