package com.avenzur.erp.core.infrastructure.config;

import com.avenzur.erp.core.infrastructure.multitenancy.CentralDataSourceProperties;
import com.avenzur.erp.core.infrastructure.multitenancy.TenantDataSourceProperties;
import com.avenzur.erp.core.infrastructure.multitenancy.TenantRoutingDataSource;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;

@Configuration
@EnableConfigurationProperties({CentralDataSourceProperties.class, TenantDataSourceProperties.class})
public class DataSourceConfig {

    @Bean
    public HikariDataSource centralDataSource(CentralDataSourceProperties props) {
        var ds = new HikariDataSource();
        ds.setJdbcUrl(props.getUrl());
        ds.setUsername(props.getUsername());
        ds.setPassword(props.getPassword());
        ds.setMaximumPoolSize(props.getHikari().getMaximumPoolSize());
        ds.setMinimumIdle(props.getHikari().getMinimumIdle());
        ds.setPoolName("central");
        return ds;
    }

    @Bean
    public JdbcClient centralJdbc(HikariDataSource centralDataSource) {
        return JdbcClient.create(centralDataSource);
    }

    @Bean
    public PlatformTransactionManager centralTransactionManager(HikariDataSource centralDataSource) {
        return new DataSourceTransactionManager(centralDataSource);
    }

    @Bean
    @Primary
    public DataSource dataSource(TenantDataSourceProperties tenantProps,
                                 HikariDataSource centralDataSource) {
        return new TenantRoutingDataSource(tenantProps, centralDataSource);
    }

    @Bean
    @Primary
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
