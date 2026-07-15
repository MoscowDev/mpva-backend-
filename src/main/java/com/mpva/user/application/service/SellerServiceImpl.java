package com.mpva.user.application.service;

import com.mpva.user.application.dto.SellerDtos;
import com.mpva.user.domain.aggregate.Seller;
import com.mpva.user.infrastructure.persistence.SellerRepository;
import com.mpva.user.mapper.SellerMapper;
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
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellerRepository;
    private final SellerMapper sellerMapper;
    private final UserRepository userRepository;
    private final DomainEventPublisher eventPublisher;

    public SellerServiceImpl(SellerRepository sellerRepository,
                             SellerMapper sellerMapper,
                             UserRepository userRepository,
                             DomainEventPublisher eventPublisher) {
        this.sellerRepository = sellerRepository;
        this.sellerMapper = sellerMapper;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public SellerDtos.SellerResponse registerSeller(SellerDtos.CreateSellerRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        
        if (sellerRepository.existsById(user.getId())) {
            throw new DuplicateResourceException("Seller profile already exists for this user");
        }

        Seller seller = Seller.create(user);
        seller = sellerRepository.save(seller);
        
        if (user.getProfileType() == ProfileType.NONE) {
            user.setProfileType(ProfileType.SELLER);
        } else if (user.getProfileType() == ProfileType.BUYER) {
            user.setProfileType(ProfileType.BOTH);
        }
        userRepository.save(user);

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
