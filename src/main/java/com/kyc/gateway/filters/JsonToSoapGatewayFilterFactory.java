package com.kyc.gateway.filters;

import com.kyc.core.constants.SoapConstants;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.NettyWriteResponseFilter;
import org.springframework.cloud.gateway.filter.OrderedGatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyRequestBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyResponseBodyGatewayFilterFactory;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

@Component
public class JsonToSoapGatewayFilterFactory extends AbstractGatewayFilterFactory<JsonToSoapGatewayFilterFactory.Config> {


    @Autowired
    private ModifyRequestBodyGatewayFilterFactory modifyRequest;
    @Autowired
    private ModifyResponseBodyGatewayFilterFactory modifyResponse;
    @Autowired
    private ApplicationContext applicationContext;

    public JsonToSoapGatewayFilterFactory() {
        super(JsonToSoapGatewayFilterFactory.Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {

        GatewayFilter request = modifyRequest.apply(c -> c
                .setInClass(String.class)
                .setOutClass(String.class)
                .setRewriteFunction(applicationContext.getBean(config.getRewriteRequestFunction(),RewriteFunction.class))
                .setContentType(SoapConstants.SOAP_CONTENT_TYPE));

        GatewayFilter response = modifyResponse.apply(c -> c
                .setInClass(String.class)
                .setOutClass(String.class)
                .setRewriteFunction(applicationContext.getBean(config.getRewriteResponseFunction(),RewriteFunction.class))
                .setNewContentType(MediaType.APPLICATION_JSON_VALUE));

        GatewayFilter filter = (exchange, chain) -> {

            ServerHttpRequest newRequest = exchange.getRequest()
                    .mutate()
                    .method(HttpMethod.POST)
                    .headers(h -> {
                        h.remove(HttpHeaders.ACCEPT_ENCODING);
                        h.set(HttpHeaders.ACCEPT, MediaType.TEXT_XML_VALUE);
                        h.set("SOAPAction", "\"" + config.getSoapAction() + "\"");
                    })
                    .build();

            ServerWebExchange mutateExchange = exchange.mutate().request(newRequest).build();

            return response.filter(mutateExchange, ex -> request.filter(ex,chain));
        };
        return new OrderedGatewayFilter(filter,NettyWriteResponseFilter.WRITE_RESPONSE_FILTER_ORDER - 1);
    }


    @Data
    public static class Config{

        private String rewriteRequestFunction;
        private String rewriteResponseFunction;
        private String soapAction;
    }
}
