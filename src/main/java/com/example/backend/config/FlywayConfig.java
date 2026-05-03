package com.example.backend.config;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {

	@Bean
	Flyway flyway(DataSource dataSource) {
		return Flyway.configure()
				.dataSource(dataSource)
				.locations("classpath:db/migration")
				.baselineOnMigrate(true)
				.load();
	}

	@Bean
	Object flywayInitializer(Flyway flyway) {
		flyway.migrate();
		return new Object();
	}

	@Bean
	static BeanFactoryPostProcessor entityManagerDependsOnFlyway() {
		return beanFactory -> {
			if (beanFactory.containsBeanDefinition("entityManagerFactory")) {
				BeanDefinition definition = beanFactory.getBeanDefinition("entityManagerFactory");
				definition.setDependsOn("flywayInitializer");
			}
		};
	}
}
