package com.kyc.gateway.configuration;

import com.kyc.core.soap.SoapParser;
import com.kyc.core.soap.SoapTemplateRenderer;
import com.kyc.gateway.rewrites.GetCustomerPaymentMethodsReqRewrite;
import com.kyc.gateway.rewrites.GetCustomerPaymentMethodsRespRewrite;
import com.kyc.gateway.rewrites.GetHistoricalPaymentsReqRewrite;
import com.kyc.gateway.rewrites.GetHistoricalPaymentsRespRewrite;
import com.kyc.gateway.rewrites.GetPaymentReqRewrite;
import com.kyc.gateway.rewrites.GetPaymentRespRewrite;
import com.kyc.gateway.rewrites.MakePaymentReqRewrite;
import com.kyc.gateway.rewrites.MakePaymentRespRewrite;
import com.kyc.gateway.rewrites.UpdateCustomerPaymentMethodsReqRewrite;
import com.kyc.gateway.rewrites.UpdateCustomerPaymentMethodsRespRewrite;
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

    @Bean(name = "getHistoricalPaymentsReqRewrite")
    public RewriteFunction<String,String> getHistoricalPaymentsReqRewrite(SoapTemplateRenderer soapTemplateRenderer){
        return new GetHistoricalPaymentsReqRewrite(soapTemplateRenderer);
    }

    @Bean(name = "getHistoricalPaymentsRespRewrite")
    public RewriteFunction<String,String> getHistoricalPaymentsRespRewrite(JsonMapper jsonMapper, SoapParser soapParser){
        return new GetHistoricalPaymentsRespRewrite(jsonMapper,soapParser);
    }

    @Bean(name = "getPaymentReqRewrite")
    public RewriteFunction<String,String> getPaymentReqRewrite(SoapTemplateRenderer soapTemplateRenderer){
        return new GetPaymentReqRewrite(soapTemplateRenderer);
    }

    @Bean(name = "getPaymentRespRewrite")
    public RewriteFunction<String,String> getPaymentRespRewrite(JsonMapper jsonMapper, SoapParser soapParser){
        return new GetPaymentRespRewrite(jsonMapper,soapParser);
    }

    @Bean(name = "updateCustomerPaymentMethodsReqRewrite")
    public RewriteFunction<String,String> updateCustomerPaymentMethodsReqRewrite(SoapTemplateRenderer soapTemplateRenderer,
                                                                                 JsonMapper jsonMapper){
        return new UpdateCustomerPaymentMethodsReqRewrite(soapTemplateRenderer,jsonMapper);
    }

    @Bean(name = "updateCustomerPaymentMethodsRespRewrite")
    public RewriteFunction<String,String> updateCustomerPaymentMethodsRespRewrite(JsonMapper jsonMapper, SoapParser soapParser){
        return new UpdateCustomerPaymentMethodsRespRewrite(jsonMapper,soapParser);
    }

    @Bean(name = "makePaymentReqRewrite")
    public RewriteFunction<String,String> makePaymentReqRewrite(SoapTemplateRenderer soapTemplateRenderer,
                                                                                 JsonMapper jsonMapper){
        return new MakePaymentReqRewrite(soapTemplateRenderer,jsonMapper);
    }

    @Bean(name = "makePaymentRespRewrite")
    public RewriteFunction<String,String> makePaymentRespRewrite(JsonMapper jsonMapper, SoapParser soapParser){
        return new MakePaymentRespRewrite(jsonMapper,soapParser);
    }
}
