package com.interactive_learning_portal.backend.payment.repository;

import com.interactive_learning_portal.backend.payment.entity.InvoiceMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceMetadataRepository extends JpaRepository<InvoiceMetadata, Long> {

    Optional<InvoiceMetadata> findByPurchaseId(Long purchaseId);

    Optional<InvoiceMetadata> findByInvoiceNumber(String invoiceNumber);

    boolean existsByPurchaseId(Long purchaseId);
}