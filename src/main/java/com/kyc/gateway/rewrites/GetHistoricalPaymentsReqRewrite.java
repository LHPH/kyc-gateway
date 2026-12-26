package com.kyc.gateway.rewrites;

import com.kyc.core.enums.KycUserTypeEnum;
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
import java.util.Objects;

import static com.kyc.core.constants.GeneralConstants.CHANNEL;
import static com.kyc.gateway.constants.AppConstants.ATTR_USER_TYPE;
import static com.kyc.gateway.constants.TemplateConstants.CUSTOMER;
import static com.kyc.gateway.constants.TemplateConstants.FINISH_DATE;
import static com.kyc.gateway.constants.TemplateConstants.LIMIT;
import static com.kyc.gateway.constants.TemplateConstants.START_DATE;
import static com.kyc.gateway.constants.TemplateConstants.STATUS;
import static com.kyc.gateway.constants.TemplateConstants.TEMPLATE_GET_HISTORICAL_PAYMENTS;
import static com.kyc.gateway.constants.TemplateConstants.TOKEN;

@RequiredArgsConstructor
public class GetHistoricalPaymentsReqRewrite implements RewriteFunction<String,String> {

    private final SoapTemplateRenderer soapTemplateRenderer;

    @Override
    public Publisher<String> apply(ServerWebExchange exchange, @Nullable String body) {

        Map<String,Object> values = new HashMap<>();
        values.put(TOKEN, HttpUtil.getAuth(exchange));
        values.put(CHANNEL, HttpUtil.getChannelById(exchange).name());

        String role = Objects.toString(exchange.getAttributes().get(ATTR_USER_TYPE),null);
        if(role!=null && KycUserTypeEnum.EXECUTIVE.equals(KycUserTypeEnum.getInstance(role))){

            processQueryParam(exchange,values,"customer",CUSTOMER);
        }

        processQueryParam(exchange,values,"start_date",START_DATE);
        processQueryParam(exchange,values,"finish_date",FINISH_DATE);
        processQueryParam(exchange,values,"status",STATUS);
        values.put(LIMIT,10);


        return Mono.just(soapTemplateRenderer.render(TEMPLATE_GET_HISTORICAL_PAYMENTS,values));
    }

    private void processQueryParam(ServerWebExchange exchange,Map<String,Object> variables,
                                   String paramName, String templateName) {

        String value = HttpUtil.getQueryParam(exchange,paramName);
        if(value!=null){
            variables.put(templateName,value);
        }
    }
}
