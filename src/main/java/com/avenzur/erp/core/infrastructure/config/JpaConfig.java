package com.avenzur.erp.core.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = {
        "com.avenzur.erp.iam.domain.repository",
        "com.avenzur.erp.catalog.domain.repository",
        "com.avenzur.erp.inventory.domain.repository",
        "com.avenzur.erp.sales.domain.repository",
        "com.avenzur.erp.purchasing.domain.repository",
        "com.avenzur.erp.accounting.domain.repository",
        "com.avenzur.erp.customer.domain.repository",
        "com.avenzur.erp.core.domain.repository"
})
public class JpaConfig {
}
