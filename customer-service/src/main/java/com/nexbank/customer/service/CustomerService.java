package com.nexbank.customer.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.nexbank.customer.config.StorageProperties;
import com.nexbank.customer.dto.CustomerRequest;
import com.nexbank.customer.dto.CustomerResponse;
import com.nexbank.customer.dto.KycDecisionRequest;
import com.nexbank.customer.dto.KycResponse;
import com.nexbank.customer.entity.Customer;
import com.nexbank.customer.entity.KycDocument;
import com.nexbank.customer.entity.KycStatus;
import com.nexbank.customer.exception.ApiException;
import com.nexbank.customer.repository.CustomerRepository;
import com.nexbank.customer.repository.KycDocumentRepository;

@Service
public class CustomerService {

    private static final Set<String> ALLOWED_TYPES = Set.of("application/pdf", "image/jpeg", "image/png");
    private static final Set<String> DOCUMENT_TYPES = Set.of("AADHAAR", "PAN", "PASSPORT", "DRIVING_LICENSE");

    private final CustomerRepository customerRepository;
    private final KycDocumentRepository kycRepository;
    private final Path storageDir;

    public CustomerService(CustomerRepository customerRepository,
            KycDocumentRepository kycRepository,
            StorageProperties storage) {
        this.customerRepository = customerRepository;
        this.kycRepository = kycRepository;
        this.storageDir = Path.of(storage.getKycDir()).toAbsolutePath().normalize();
    }

    @Transactional
    public CustomerResponse saveProfile(UUID userId, CustomerRequest request) {
        Customer customer = customerRepository.findByUserId(userId)
                .map(c -> {
                    c.updateProfile(request.fullName().trim(), request.phone(),
                            request.dateOfBirth(), request.address().trim());
                    return c;
                })
                .orElseGet(() -> customerRepository.save(new Customer(userId,
                        request.fullName().trim(), request.phone(),
                        request.dateOfBirth(), request.address().trim())));
        return toResponse(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getProfile(UUID userId) {
        return toResponse(findCustomer(userId));
    }

    @Transactional
    public KycResponse submitKyc(UUID userId, String documentType, MultipartFile file) {
        Customer customer = findCustomer(userId);

        if (!DOCUMENT_TYPES.contains(documentType)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported document type");
        }
        if (customer.getKycStatus() == KycStatus.APPROVED) {
            throw new ApiException(HttpStatus.CONFLICT, "KYC is already approved");
        }
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "File is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only PDF, JPG or PNG files are allowed");
        }

        // Safe name: random UUID, original name is never used
        String extension = switch (contentType) {
            case "application/pdf" ->
                ".pdf";
            case "image/jpeg" ->
                ".jpg";
            default ->
                ".png";
        };
        String storedName = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(storageDir);
            Path target = storageDir.resolve(storedName).normalize();
            if (!target.startsWith(storageDir)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file name");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the file");
        }

        KycDocument doc = kycRepository.save(new KycDocument(customer, documentType, storedName, contentType));
        customer.setKycStatus(KycStatus.PENDING);
        return toKycResponse(doc);
    }

    @Transactional(readOnly = true)
    public List<KycResponse> pendingKyc() {
        return kycRepository.findByStatusWithCustomer(KycStatus.PENDING).stream()
                .map(this::toKycResponse).toList();
    }

    @Transactional
    public KycResponse decide(UUID documentId, KycDecisionRequest request) {
        KycDocument doc = kycRepository.findById(documentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "KYC document not found"));
        if (doc.getStatus() != KycStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "This document is already reviewed");
        }
        boolean approve = request.approve();
        if (!approve && (request.note() == null || request.note().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A reason is required to reject");
        }
        KycStatus result = approve ? KycStatus.APPROVED : KycStatus.REJECTED;
        doc.decide(result, request.note());
        doc.getCustomer().setKycStatus(result);
        return toKycResponse(doc);
    }

    private Customer findCustomer(UUID userId) {
        return customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Customer profile not found. Create your profile first"));
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getUserId(), c.getFullName(), c.getPhone(),
                c.getDateOfBirth(), c.getAddress(), c.getKycStatus().name());
    }

    private KycResponse toKycResponse(KycDocument d) {
        return new KycResponse(d.getId(), d.getCustomer().getId(), d.getCustomer().getFullName(),
                d.getDocumentType(), d.getStatus().name(), d.getReviewNote());
    }
}
