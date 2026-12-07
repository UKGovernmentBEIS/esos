package uk.gov.esos.api.workflow.bpmn.flowable.config;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@Log4j2
@ConditionalOnProperty(name = "flowable.process.enabled", havingValue = "true", matchIfMissing = false)
public class FlowableDependsOnLiquibaseConfigurer implements BeanFactoryPostProcessor {

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        final String liquibaseBeanName = "liquibase";
        final String flowableBeanName = "processEngine";
        
        if(!beanFactory.containsBeanDefinition(flowableBeanName)) {
        	log.warn("Flowable process engine bean not found");
        	return;
        }
        
        if(!beanFactory.containsBeanDefinition(liquibaseBeanName)) {
        	log.warn("Liquibase bean not found");
        	return;
        }
        
		beanFactory.getBeanDefinition(flowableBeanName).setDependsOn(liquibaseBeanName);
    }
}
