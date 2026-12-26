package com.kyc.gateway.rewrites;

import com.kyc.core.soap.SoapTemplateRenderer;
import com.kyc.core.util.HttpUtil;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static com.kyc.core.constants.GeneralConstants.CHANNEL;
import static com.kyc.gateway.constants.TemplateConstants.FOLIO;
import static com.kyc.gateway.constants.TemplateConstants.REFERENCE;
import static com.kyc.gateway.constants.TemplateConstants.TEMPLATE_GET_PAYMENT;
import static com.kyc.gateway.constants.TemplateConstants.TOKEN;

@RequiredArgsConstructor
public class GetPaymentReqRewrite implements RewriteFunction<String,String> {

    private final SoapTemplateRenderer soapTemplateRenderer;

    @Override
    public Publisher<String> apply(ServerWebExchange exchange, @Nullable String body) {

        Map<String,Object> values = new HashMap<>();
        values.put(TOKEN, HttpUtil.getAuth(exchange));
        values.put(CHANNEL, HttpUtil.getChannelById(exchange).name());

        String folio = HttpUtil.getQueryParam(exchange, FOLIO);
        if(folio != null){
            values.put(FOLIO, folio);
        }
        else {
            values.put(REFERENCE,HttpUtil.getQueryParam(exchange, REFERENCE));
        }
        return Mono.just(soapTemplateRenderer.render(TEMPLATE_GET_PAYMENT,values));
    }
}
