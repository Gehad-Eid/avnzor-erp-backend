package com.avnzor.erp.core.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = {
        "com.avnzor.erp.iam.domain.repository",
        "com.avnzor.erp.catalog.domain.repository",
        "com.avnzor.erp.inventory.domain.repository",
        "com.avnzor.erp.sales.domain.repository",
        "com.avnzor.erp.purchasing.domain.repository",
        "com.avnzor.erp.accounting.domain.repository",
        "com.avnzor.erp.customer.domain.repository",
        "com.avnzor.erp.core.domain.repository"
})
public class JpaConfig {
}
