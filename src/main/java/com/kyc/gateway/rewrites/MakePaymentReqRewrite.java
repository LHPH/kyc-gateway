package com.kyc.gateway.rewrites;

import com.kyc.core.enums.KycChannelEnum;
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
import static com.kyc.gateway.constants.TemplateConstants.AMOUNT;
import static com.kyc.gateway.constants.TemplateConstants.BILL;
import static com.kyc.gateway.constants.TemplateConstants.CHANNEL_ID;
import static com.kyc.gateway.constants.TemplateConstants.METHOD;
import static com.kyc.gateway.constants.TemplateConstants.MOTIVE;
import static com.kyc.gateway.constants.TemplateConstants.OFFICE;
import static com.kyc.gateway.constants.TemplateConstants.REFERENCE;
import static com.kyc.gateway.constants.TemplateConstants.TEMPLATE_MAKE_PAYMENT;
import static com.kyc.gateway.constants.TemplateConstants.TOKEN;

@RequiredArgsConstructor
public class MakePaymentReqRewrite implements RewriteFunction<String,String> {

    private final SoapTemplateRenderer soapTemplateRenderer;
    private final JsonMapper jsonMapper;

    @Override
    public Publisher<String> apply(ServerWebExchange exchange, @Nullable String body) {

        KycChannelEnum channel = HttpUtil.getChannelById(exchange);

        Map<String,Object> values = new HashMap<>();
        values.put(TOKEN, HttpUtil.getAuth(exchange));
        values.put(CHANNEL, channel.name());

        JsonNode payload = jsonMapper.readValue(body, JsonNode.class);
        values.put(BILL, payload.get("bill").asString());
        values.put(CHANNEL_ID,channel.getId());
        values.put(METHOD,payload.get("method").asString());
        values.put(AMOUNT,payload.get("amount").asString());
        values.put(MOTIVE,payload.get("motive").asString());
        values.put(REFERENCE,payload.get("reference").asString());
        values.put(OFFICE,payload.get("office").asString());

        return Mono.just(soapTemplateRenderer.render(TEMPLATE_MAKE_PAYMENT,values));
    }
}
