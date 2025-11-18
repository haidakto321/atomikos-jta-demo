package com.example.demo.config;

import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import com.atomikos.jdbc.AtomikosDataSourceBean;

@Configuration
@EnableJpaRepositories(basePackages = "com.example.demo.database.db1", entityManagerFactoryRef = "entityManagerFactory1", transactionManagerRef = "transactionManager")
public class Database1ConfigPostgresql {

    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource.db1")
    public DataSourceProperties dataSourceProperties1() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "dataSource1", initMethod = "init", destroyMethod = "close")
    public DataSource dataSource1() {
        // AtomikosDataSourceBean is the XA-compatible wrapper
        AtomikosDataSourceBean xaDataSource = new AtomikosDataSourceBean();
        DataSourceProperties properties = dataSourceProperties1();
        xaDataSource.setUniqueResourceName("db1Xa");
        // Use the PostgreSQL XA driver class name
        xaDataSource.setXaDataSourceClassName("org.postgresql.xa.PGXADataSource");
        xaDataSource.setPoolSize(10);
        xaDataSource.setBorrowConnectionTimeout(60);
        xaDataSource.setMaxLifetime(600000); //10 minutes

        // Set properties specific to PGXADataSource
        Properties xaProperties = new Properties();
        xaProperties.setProperty("user", properties.getUsername());
        xaProperties.setProperty("password", properties.getPassword());
        xaProperties.setProperty("url", properties.getUrl());
        xaDataSource.setXaProperties(xaProperties);

        return xaDataSource;
    }

    @Primary
    @Bean(name = "entityManagerFactory1")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory1(
            @Qualifier("dataSource1") DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setJtaDataSource(dataSource);
        emf.setPackagesToScan("com.example.demo.dao.db1");
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        Properties jpaProperties = new Properties();
        jpaProperties.put("hibernate.hbm2ddl.auto", "update");
        jpaProperties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        // jpaProperties.put("hibernate.transaction.manager_lookup_class",
        // "com.atomikos.icatch.jta.hibernate3.TransactionManagerLookup");
        // jpaProperties.put("hibernate.transaction.factory_class",
        // "org.hibernate.engine.transaction.jta.platform.internal.AtomikosJtaPlatform");
        // jpaProperties.put("hibernate.transaction.jta.platform",
        // "org.hibernate.engine.transaction.jta.platform.internal.AtomikosJtaPlatform");
        // jpaProperties.put("jakarta.persistence.transactionType", "JTA"); // Important
        // for JPA 3.x

        jpaProperties.put("jakarta.persistence.transactionType", "JTA");
        // Hibernate 5/6 + Atomikos:
        jpaProperties.put("hibernate.transaction.coordinator_class", "jta");
        jpaProperties.put("hibernate.transaction.jta.platform",
                "org.hibernate.engine.transaction.jta.platform.internal.AtomikosJtaPlatform");

        emf.setJpaProperties(jpaProperties);
        return emf;
    }

}
