package com.yourcompany.erp.identity.infrastructure.persistence;

import com.yourcompany.erp.sharedkernel.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "permissions")
@Getter
@Setter
public class PermissionJpaEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 128)
    private String code;

    @Column(length = 512)
    private String description;
}
