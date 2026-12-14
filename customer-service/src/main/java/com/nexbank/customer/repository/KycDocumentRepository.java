package com.nexbank.customer.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.nexbank.customer.entity.KycDocument;
import com.nexbank.customer.entity.KycStatus;

public interface KycDocumentRepository extends JpaRepository<KycDocument, UUID> {

    @Query("select d from KycDocument d join fetch d.customer where d.status = :status order by d.createdAt")
    List<KycDocument> findByStatusWithCustomer(KycStatus status);
}
