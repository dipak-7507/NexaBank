package com.nexbank.customer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "kyc_documents")
public class KycDocument extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(nullable = false, length = 30)
    private String documentType;

    // Generated safe file name on disk, never the user's original name
    @Column(nullable = false)
    private String storedFileName;

    @Column(nullable = false, length = 100)
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private KycStatus status = KycStatus.PENDING;

    @Column(length = 300)
    private String reviewNote;

    protected KycDocument() {
    }

    public KycDocument(Customer customer, String documentType, String storedFileName, String contentType) {
        this.customer = customer;
        this.documentType = documentType;
        this.storedFileName = storedFileName;
        this.contentType = contentType;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getDocumentType() {
        return documentType;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public KycStatus getStatus() {
        return status;
    }

    public String getReviewNote() {
        return reviewNote;
    }

    public void decide(KycStatus status, String reviewNote) {
        this.status = status;
        this.reviewNote = reviewNote;
    }
}
