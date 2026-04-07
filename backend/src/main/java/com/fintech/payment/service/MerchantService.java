package com.fintech.payment.service;

import com.fintech.payment.dto.request.MerchantRequest;
import com.fintech.payment.dto.response.MerchantResponse;
import com.fintech.payment.entity.Merchant;
import com.fintech.payment.exception.ConflictException;
import com.fintech.payment.exception.ResourceNotFoundException;
import com.fintech.payment.repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;

    @Transactional
    public MerchantResponse create(MerchantRequest request) {
        if (merchantRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Merchant email already exists: " + request.getEmail());
        }
        if (merchantRepository.existsByName(request.getName())) {
            throw new ConflictException("Merchant name already exists: " + request.getName());
        }
        Merchant merchant = Merchant.builder()
                .name(request.getName())
                .description(request.getDescription())
                .email(request.getEmail())
                .phone(request.getPhone())
                .active(true)
                .build();
        return toResponse(merchantRepository.save(merchant));
    }

    @Transactional(readOnly = true)
    public Page<MerchantResponse> findAll(Pageable pageable) {
        return merchantRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<MerchantResponse> findAllActive() {
        return merchantRepository.findByActiveTrue().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MerchantResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Transactional
    public MerchantResponse update(Long id, MerchantRequest request) {
        Merchant merchant = getOrThrow(id);

        if (!merchant.getEmail().equals(request.getEmail())
                && merchantRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already used by another merchant");
        }

        merchant.setName(request.getName());
        merchant.setDescription(request.getDescription());
        merchant.setEmail(request.getEmail());
        merchant.setPhone(request.getPhone());
        return toResponse(merchantRepository.save(merchant));
    }

    @Transactional
    public void delete(Long id) {
        Merchant merchant = getOrThrow(id);
        merchant.setActive(false);
        merchantRepository.save(merchant);
    }

    private Merchant getOrThrow(Long id) {
        return merchantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with id: " + id));
    }

    private MerchantResponse toResponse(Merchant m) {
        return MerchantResponse.builder()
                .id(m.getId())
                .name(m.getName())
                .description(m.getDescription())
                .email(m.getEmail())
                .phone(m.getPhone())
                .active(m.isActive())
                .createdAt(m.getCreatedAt())
                .build();
    }
}
