package com.kyc.gateway.rewrites;

import com.kyc.core.soap.SoapTemplateRenderer;
import com.kyc.core.util.HttpUtil;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.Map;

import static com.kyc.core.constants.GeneralConstants.CHANNEL;
import static com.kyc.gateway.constants.TemplateConstants.ACCOUNT;
import static com.kyc.gateway.constants.TemplateConstants.ACTIVE;
import static com.kyc.gateway.constants.TemplateConstants.AUTHORIZE;
import static com.kyc.gateway.constants.TemplateConstants.DIRECT_DEBIT;
import static com.kyc.gateway.constants.TemplateConstants.ID;
import static com.kyc.gateway.constants.TemplateConstants.METHOD;
import static com.kyc.gateway.constants.TemplateConstants.TEMPLATE_UPDATE_CUSTOMER_PAYMENT_METHOD;
import static com.kyc.gateway.constants.TemplateConstants.TOKEN;

@RequiredArgsConstructor
public class UpdateCustomerPaymentMethodsReqRewrite implements RewriteFunction<String, String> {

    private final SoapTemplateRenderer soapTemplateRenderer;
    private final JsonMapper jsonMapper;

    @Override
    public Publisher<String> apply(ServerWebExchange exchange, @Nullable String body) {

        Map<String,Object> values = new HashMap<>();
        values.put(TOKEN, HttpUtil.getAuth(exchange));
        values.put(CHANNEL, HttpUtil.getChannelById(exchange).name());

        JsonNode payload = jsonMapper.readValue(body, JsonNode.class);
        values.put(ID, payload.get("id").asString());
        values.put(METHOD,payload.get("method_id").asString());
        values.put(ACCOUNT,payload.get("account").asString());
        values.put(DIRECT_DEBIT,payload.get("direct_debit").asString());
        values.put(AUTHORIZE,payload.get("authorize").asString());
        values.put(ACTIVE,payload.get("active").asString());

        return Mono.just(soapTemplateRenderer.render(TEMPLATE_UPDATE_CUSTOMER_PAYMENT_METHOD,values));
    }
}
