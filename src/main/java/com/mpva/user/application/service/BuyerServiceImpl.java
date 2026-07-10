package com.mpva.user.application.service;

import com.mpva.user.application.dto.BuyerDtos;
import com.mpva.user.domain.aggregate.Buyer;
import com.mpva.user.infrastructure.persistence.BuyerRepository;
import com.mpva.user.mapper.BuyerMapper;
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
public class BuyerServiceImpl implements BuyerService {

    private final BuyerRepository buyerRepository;
    private final BuyerMapper buyerMapper;
    private final PasswordEncoder passwordEncoder;
    private final DomainEventPublisher eventPublisher;

    public BuyerServiceImpl(BuyerRepository buyerRepository,
                            BuyerMapper buyerMapper,
                            PasswordEncoder passwordEncoder,
                            DomainEventPublisher eventPublisher) {
        this.buyerRepository = buyerRepository;
        this.buyerMapper = buyerMapper;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public BuyerDtos.BuyerResponse registerBuyer(BuyerDtos.CreateBuyerRequest request) {
        String encodedPassword = passwordEncoder.encode(request.password());
        Buyer buyer = Buyer.create(
                request.email(),
                request.name(),
                encodedPassword,
                request.budget()
        );
        buyer = buyerRepository.save(buyer);
        eventPublisher.publishAll(buyer);
        return buyerMapper.toResponse(buyer);
    }

    @Override
    @Transactional(readOnly = true)
    public BuyerDtos.BuyerResponse getBuyerById(String id) {
        Buyer buyer = buyerRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Buyer", id));
        return buyerMapper.toResponse(buyer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BuyerDtos.BuyerResponse> getAllBuyers() {
        return buyerRepository.findAll().stream()
                .filter(b -> !b.isDeleted())
                .map(buyerMapper::toResponse)
                .collect(Collectors.toList());
    }
}
