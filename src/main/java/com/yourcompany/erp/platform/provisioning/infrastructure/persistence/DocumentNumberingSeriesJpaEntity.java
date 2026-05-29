package com.yourcompany.erp.platform.provisioning.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "document_numbering_series")
@Getter
@Setter
public class DocumentNumberingSeriesJpaEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "document_type", nullable = false, length = 64)
    private String documentType;

    @Column(nullable = false, length = 32)
    private String prefix = "";

    @Column(name = "next_number", nullable = false)
    private long nextNumber = 1;

    @Column(nullable = false)
    private int padding = 5;
}
