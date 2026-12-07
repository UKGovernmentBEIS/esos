package uk.gov.esos.api.mireport.common;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import java.util.Collections;
import java.util.Map;

@Configuration
public class ReportDatasourceConfig {
    private static final  String PACKAGE = "uk.gov.esos.api";

    /**
     * On startup, Hibernate normally checks that every {@code @Entity} it knows about has
     * a matching table (or view). {@code PACKAGE} below scans the whole app, so it finds
     * ALL ~41 entities — but each regulator's reporting schema (e.g. sch_report_ea) only
     * has views for the ~17 entities actually meant to be reported (see
     * changelog_mi_reports_views.xml). Entities like AccountIdentifier were never given a
     * view there on purpose, so without this, Hibernate fails to start looking for a view
     * that isn't supposed to exist. This setting just turns that check off for these 5
     * read-only datasources.
     */
    private static final Map<String, String> NO_SCHEMA_VALIDATION =
            Collections.singletonMap("hibernate.hbm2ddl.auto", "none");

    @Bean
    @ConfigurationProperties(prefix="report-datasource-ea")
    public DataSourceProperties reportEaDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "report-datasource-ea.hikari")
    public HikariDataSource reportEaDataSource() {
        return reportEaDataSourceProperties().initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "reportEaEntityManager")
    public LocalContainerEntityManagerFactoryBean reportEaEntityManagerFactory(EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(reportEaDataSource())
                .persistenceUnit("reportEa")
                .packages(PACKAGE)
                .properties(NO_SCHEMA_VALIDATION)
                .build();
    }

    @Bean
    @ConfigurationProperties(prefix="report-datasource-sepa")
    public DataSourceProperties reportSepaDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "report-datasource-sepa.hikari")
    public HikariDataSource reportSepaDataSource() {
        return reportSepaDataSourceProperties().initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "reportSepaEntityManager")
    public LocalContainerEntityManagerFactoryBean reportSepaEntityManagerFactory(EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(reportSepaDataSource())
                .persistenceUnit("reportSepa")
                .packages(PACKAGE)
                .properties(NO_SCHEMA_VALIDATION)
                .build();
    }

    @Bean
    @ConfigurationProperties(prefix="report-datasource-niea")
    public DataSourceProperties reportNieaDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "report-datasource-niea.hikari")
    public HikariDataSource reportNieaDataSource() {
        return reportNieaDataSourceProperties().initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "reportNieaEntityManager")
    public LocalContainerEntityManagerFactoryBean reportNieaEntityManagerFactory(EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(reportNieaDataSource())
                .persistenceUnit("reportNiea")
                .packages(PACKAGE)
                .properties(NO_SCHEMA_VALIDATION)
                .build();
    }

    @Bean
    @ConfigurationProperties(prefix="report-datasource-opred")
    public DataSourceProperties reportOpredDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "report-datasource-opred.hikari")
    public HikariDataSource reportOpredDataSource() {
        return reportOpredDataSourceProperties().initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "reportOpredEntityManager")
    public LocalContainerEntityManagerFactoryBean reportOpredEntityManagerFactory(EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(reportOpredDataSource())
                .persistenceUnit("reportOpred")
                .packages(PACKAGE)
                .properties(NO_SCHEMA_VALIDATION)
                .build();
    }

    @Bean
    @ConfigurationProperties(prefix="report-datasource-nrw")
    public DataSourceProperties reportNrwDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "report-datasource-nrw.hikari")
    public HikariDataSource reportNrwDataSource() {
        return reportNrwDataSourceProperties().initializeDataSourceBuilder().type(HikariDataSource.class).build();
    }

    @Bean(name = "reportNrwEntityManager")
    public LocalContainerEntityManagerFactoryBean reportNrwEntityManagerFactory(EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(reportNrwDataSource())
                .persistenceUnit("reportNrw")
                .packages(PACKAGE)
                .properties(NO_SCHEMA_VALIDATION)
                .build();
    }
}
