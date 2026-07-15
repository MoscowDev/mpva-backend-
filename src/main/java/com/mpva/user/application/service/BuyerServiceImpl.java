package com.mpva.user.application.service;

import com.mpva.user.application.dto.BuyerDtos;
import com.mpva.user.domain.aggregate.Buyer;
import com.mpva.user.infrastructure.persistence.BuyerRepository;
import com.mpva.user.mapper.BuyerMapper;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.DuplicateResourceException;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.user.infrastructure.persistence.UserRepository;
import com.mpva.user.domain.aggregate.User;
import com.mpva.user.domain.aggregate.ProfileType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BuyerServiceImpl implements BuyerService {

    private final BuyerRepository buyerRepository;
    private final BuyerMapper buyerMapper;
    private final UserRepository userRepository;
    private final DomainEventPublisher eventPublisher;

    public BuyerServiceImpl(BuyerRepository buyerRepository,
                            BuyerMapper buyerMapper,
                            UserRepository userRepository,
                            DomainEventPublisher eventPublisher) {
        this.buyerRepository = buyerRepository;
        this.buyerMapper = buyerMapper;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public BuyerDtos.BuyerResponse registerBuyer(BuyerDtos.CreateBuyerRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        
        if (buyerRepository.existsById(user.getId())) {
            throw new DuplicateResourceException("Buyer profile already exists for this user");
        }

        Buyer buyer = Buyer.create(user, request.budget());
        buyer = buyerRepository.save(buyer);
        
        if (user.getProfileType() == ProfileType.NONE) {
            user.setProfileType(ProfileType.BUYER);
        } else if (user.getProfileType() == ProfileType.SELLER) {
            user.setProfileType(ProfileType.BOTH);
        }
        userRepository.save(user);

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
