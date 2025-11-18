// package com.example.demo.config;

// import java.util.Properties;

// import javax.sql.DataSource;

// import org.springframework.beans.factory.annotation.Qualifier;
// import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
// import org.springframework.boot.context.properties.ConfigurationProperties;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.context.annotation.Primary;
// import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
// import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
// import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

// import com.atomikos.jdbc.AtomikosDataSourceBean;

// @Configuration
// @EnableJpaRepositories(basePackages = "com.example.demo.database.db1", entityManagerFactoryRef = "entityManagerFactory1", transactionManagerRef = "transactionManager")
// public class Database1ConfigOracle {

//     @Bean
//     @Primary
//     @ConfigurationProperties(prefix = "spring.datasource.db1")
//     public DataSourceProperties dataSourceProperties1() {
//         return new DataSourceProperties();
//     }

//     @Primary
//     @Bean(name = "dataSource1", initMethod = "init", destroyMethod = "close")
//     public DataSource dataSource1() {
//         AtomikosDataSourceBean xaDataSource = new AtomikosDataSourceBean();
//         DataSourceProperties properties = dataSourceProperties1();

//         xaDataSource.setUniqueResourceName("db1Xa");
//         // Oracle XA driver (client-side)
//         xaDataSource.setXaDataSourceClassName("oracle.jdbc.xa.client.OracleXADataSource"); // [5](https://docs.oracle.com/en/database/oracle/oracle-database/23//jajdb/oracle/jdbc/xa/client/OracleXADataSource.html)
//         xaDataSource.setPoolSize(10);
//         xaDataSource.setBorrowConnectionTimeout(60);
//         xaDataSource.setMaxLifetime(600); // 10 minutes

//         Properties xaProps = new Properties();
//         xaProps.setProperty("user", properties.getUsername());
//         xaProps.setProperty("password", properties.getPassword());
//         xaProps.setProperty("URL", properties.getUrl());
//         xaDataSource.setXaProperties(xaProps);

//         return xaDataSource;
//     }

//     @Primary
//     @Bean(name = "entityManagerFactory1")
//     public LocalContainerEntityManagerFactoryBean entityManagerFactory1(
//             @Qualifier("dataSource1") DataSource dataSource) {

//         LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
//         emf.setJtaDataSource(dataSource);
//         emf.setPackagesToScan("com.example.demo.dao.db1");
//         emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

//         Properties jpaProperties = new Properties();
//         jpaProperties.put("hibernate.hbm2ddl.auto", "update");
//         // Hibernate 6 / Spring Boot 3.x: use OracleDialect
//         jpaProperties.put("hibernate.dialect", "org.hibernate.dialect.OracleDialect");
//         jpaProperties.put("jakarta.persistence.transactionType", "JTA");
//         jpaProperties.put("hibernate.transaction.coordinator_class", "jta");
//         jpaProperties.put("hibernate.transaction.jta.platform",
//                 "org.hibernate.engine.transaction.jta.platform.internal.AtomikosJtaPlatform");

//         // Optional: set default schema if you need to target a specific Oracle schema
//         // jpaProperties.put("hibernate.default_schema", "YOUR_SCHEMA");

//         emf.setJpaProperties(jpaProperties);
//         return emf;
//     }

// }
