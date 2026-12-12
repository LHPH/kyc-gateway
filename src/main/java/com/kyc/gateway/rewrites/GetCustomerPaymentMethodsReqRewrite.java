package com.kyc.gateway.rewrites;

import com.kyc.core.enums.KycChannelEnum;
import com.kyc.core.soap.SoapTemplateRenderer;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.math.NumberUtils;
import org.jspecify.annotations.Nullable;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.kyc.core.constants.GeneralConstants.CHANNEL;
import static com.kyc.core.constants.TokenConstants.BEARER_TOKEN_PREFIX;


@RequiredArgsConstructor
public class GetCustomerPaymentMethodsReqRewrite implements RewriteFunction<String, String> {

    private final SoapTemplateRenderer soapTemplateRenderer;

    @Override
    public Publisher<String> apply(ServerWebExchange exchange, @Nullable String body) {

        HttpHeaders httpHeaders = exchange.getRequest().getHeaders();

        String token = Objects.requireNonNull(httpHeaders.getFirst(HttpHeaders.AUTHORIZATION))
                .replace(BEARER_TOKEN_PREFIX, "");

        String strChannelId = httpHeaders.getFirst(CHANNEL);
        int channelId = NumberUtils.toInt(strChannelId);

        String channel = KycChannelEnum.getInstance(channelId).name();

        Map<String,Object> values = new HashMap<>();
        values.put("token", token);
        values.put("channel", channel);

        return Mono.just(soapTemplateRenderer.render("get-customer-payment",values));
    }
}
