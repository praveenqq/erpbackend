package com.yourcompany.erp.common.pagination;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageRequest {

    @Min(0)
    private int page = 0;

    @Min(1)
    @Max(100)
    private int size = 20;

    private String sortBy = "createdAt";
    private String sortDirection = "DESC";

    public org.springframework.data.domain.PageRequest toSpringPageRequest() {
        var sort = org.springframework.data.domain.Sort.by(
                "DESC".equalsIgnoreCase(sortDirection)
                        ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC,
                sortBy);
        return org.springframework.data.domain.PageRequest.of(page, size, sort);
    }
}
