package com.smartload.config;

import com.smartload.validation.ValidationHandler;
import com.smartload.validation.handlers.DuplicateOrderIdValidationHandler;
import com.smartload.validation.handlers.OrderDateValidationHandler;
import com.smartload.validation.handlers.PayloadSizeValidationHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ValidationChainConfig {

    @Bean
    public ValidationHandler validationChain(
            PayloadSizeValidationHandler payloadSizeHandler,
            DuplicateOrderIdValidationHandler duplicateOrderIdHandler,
            OrderDateValidationHandler orderDateHandler) {

        // Fluent chain assembly:
        // payloadSize.setNext(duplicateId) → sets payloadSize.next, returns duplicateId
        // .setNext(orderDate)              → sets duplicateId.next,  returns orderDate
        payloadSizeHandler
                .setNext(duplicateOrderIdHandler)
                .setNext(orderDateHandler);

        return payloadSizeHandler;   // head of the chain
    }
}
