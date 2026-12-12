package com.kyc.gateway.rewrites;

import com.kyc.core.constants.SoapConstants;
import com.kyc.core.http.AbstractSoapToJsonResponseConverter;
import com.kyc.core.model.web.ResponseData;
import com.kyc.core.soap.SoapParser;
import com.kyc.core.util.GeneralUtil;
import com.kyc.gateway.model.CustomerPaymentMethodData;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.web.server.ServerWebExchange;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import javax.xml.xpath.XPathExpressionException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class GetCustomerPaymentMethodsRespRewrite extends AbstractSoapToJsonResponseConverter implements RewriteFunction<String, String> {

    private static final String ROOT_NODE = "/*[local-name()='GetCustomerPaymentMethodResponse']/*[local-name()='paymentMethods']";

    public GetCustomerPaymentMethodsRespRewrite(JsonMapper jsonMapper, SoapParser soapParser) {
        super(jsonMapper, soapParser);
    }

    @Override
    public Publisher<String> apply(ServerWebExchange exchange, @Nullable String body) {
        return handleSoapResponse(exchange, body);
    }

    @Override
    public Mono<String> handlingSuccessfulResponse(ServerWebExchange serverWebExchange, String s, Document document) throws XPathExpressionException {

        NodeList nodeList = getSoapParser().getNodeListFromDoc(document,
                SoapConstants.BODY_PATH+ROOT_NODE);

        List<CustomerPaymentMethodData> methods = new ArrayList<>();

        for (int i = 0; i < nodeList.getLength(); i++) {

            CustomerPaymentMethodData  methodData = new CustomerPaymentMethodData();
            Node node= nodeList.item(i);

            String id = getSoapParser().getValueFromNode(node,
                    "./*[local-name()='id']/text()");

            String method = getSoapParser().getValueFromNode(node,
                    "./*[local-name()='method']/text()");

            String account = getSoapParser().getValueFromNode(node,
                    "./*[local-name()='account']/text()");

            String directDebit = getSoapParser().getValueFromNode(node,
                    "./*[local-name()='directDebit']/text()");

            String authorize = getSoapParser().getValueFromNode(node,
                    "./*[local-name()='authorize']/text()");

            String active = getSoapParser().getValueFromNode(node,
                    "./*[local-name()='active']/text()");

            methodData.setId(GeneralUtil.convertOrNull(id,Long.class));
            methodData.setMethodId(GeneralUtil.convertOrNull(method,Integer.class));
            methodData.setAccount(account);
            methodData.setDirectDebit(Boolean.parseBoolean(directDebit));
            methodData.setAuthorize(Boolean.parseBoolean(authorize));
            methodData.setActive(Boolean.parseBoolean(active));

            methods.add(methodData);
        }

        return Mono.just(getJsonMapper().writeValueAsString(ResponseData.of(methods)));
    }
}
