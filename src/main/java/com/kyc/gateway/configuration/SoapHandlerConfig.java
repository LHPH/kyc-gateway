package com.kyc.gateway.configuration;

import com.kyc.core.soap.SoapParser;
import com.kyc.core.soap.SoapTemplateRenderer;
import com.kyc.gateway.rewrites.GetCustomerPaymentMethodsReqRewrite;
import com.kyc.gateway.rewrites.GetCustomerPaymentMethodsRespRewrite;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.TemplateEngine;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class SoapHandlerConfig {

    @Bean
    public SoapParser soapParser() throws Exception {
        return new SoapParser();
    }

    @Bean
    public SoapTemplateRenderer soapTemplateRenderer(TemplateEngine templateEngine){
        return new SoapTemplateRenderer(templateEngine);
    }

    @Bean(name = "getCustomerPaymentMethodsReqRewrite")
    public RewriteFunction<String,String> getCustomerPaymentMethodsReqRewrite(SoapTemplateRenderer soapTemplateRenderer){

        return new GetCustomerPaymentMethodsReqRewrite(soapTemplateRenderer);
    }

    @Bean(name = "getCustomerPaymentMethodsRespRewrite")
    public RewriteFunction<String,String> getCustomerPaymentMethodsRespRewrite(JsonMapper jsonMapper, SoapParser soapParser){

        return new GetCustomerPaymentMethodsRespRewrite(jsonMapper,soapParser);
    }
}
