package com.example.demo.config;

import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import com.atomikos.jdbc.AtomikosDataSourceBean;

@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.demo.db2",
    entityManagerFactoryRef = "entityManagerFactory2",
    transactionManagerRef = "transactionManager"
)
public class Database2Config {

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.db2")
    public DataSourceProperties dataSourceProperties2() {
        return new DataSourceProperties();
    }

    @Bean(name = "dataSource2", initMethod = "init", destroyMethod = "close")
    public DataSource dataSource2() {
        // AtomikosDataSourceBean is the XA-compatible wrapper
        AtomikosDataSourceBean xaDataSource = new AtomikosDataSourceBean();
        DataSourceProperties properties = dataSourceProperties2();
        xaDataSource.setUniqueResourceName("db2Xa");
        xaDataSource.setXaDataSourceClassName("org.postgresql.xa.PGXADataSource");
        xaDataSource.setPoolSize(10);
        xaDataSource.setBorrowConnectionTimeout(60);
        xaDataSource.setMaxLifetime(600); // seconds = 10 minutes

        // Properties passed through to PGXADataSource
        Properties xaProperties = new Properties();
        xaProperties.setProperty("user", properties.getUsername());
        xaProperties.setProperty("password", properties.getPassword());
        xaProperties.setProperty("url", properties.getUrl());
        xaDataSource.setXaProperties(xaProperties);

        return xaDataSource;
    }

    @Bean(name = "entityManagerFactory2")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory2(
            @Qualifier("dataSource2") DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setJtaDataSource(dataSource);
        emf.setPackagesToScan("com.example.demo.db2");
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Properties jpaProperties = new Properties();
        jpaProperties.put("hibernate.hbm2ddl.auto", "update");
        jpaProperties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        // Hibernate 6 + Atomikos: let Hibernate join the JTA transaction
        jpaProperties.put("jakarta.persistence.transactionType", "JTA");
        jpaProperties.put("hibernate.transaction.coordinator_class", "jta");
        jpaProperties.put("hibernate.transaction.jta.platform",
                "org.hibernate.engine.transaction.jta.platform.internal.AtomikosJtaPlatform");
        emf.setJpaProperties(jpaProperties);

        return emf;
    }

}
