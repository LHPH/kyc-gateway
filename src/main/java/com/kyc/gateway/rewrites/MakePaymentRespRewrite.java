package com.kyc.gateway.rewrites;

import com.kyc.core.constants.SoapConstants;
import com.kyc.core.http.AbstractSoapToJsonResponseConverter;
import com.kyc.core.model.web.ResponseData;
import com.kyc.core.soap.SoapParser;
import com.kyc.core.util.GeneralUtil;
import com.kyc.gateway.model.CustomerPaymentReceiptData;
import org.jspecify.annotations.Nullable;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.web.server.ServerWebExchange;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import javax.xml.xpath.XPathExpressionException;

public class MakePaymentRespRewrite extends AbstractSoapToJsonResponseConverter implements RewriteFunction<String, String> {

    private static final String ROOT_NODE = "/*[local-name()='MakePaymentResponse']/*[local-name()='receipt']";

    public MakePaymentRespRewrite(JsonMapper jsonMapper, SoapParser soapParser) {
        super(jsonMapper, soapParser);
    }

    @Override
    public Publisher<String> apply(ServerWebExchange exchange, @Nullable String body) {
        return handleSoapResponse(exchange, body);
    }

    @Override
    public Mono<String> handlingSuccessfulResponse(ServerWebExchange serverWebExchange, String s, Document document) throws XPathExpressionException {

        Node node= getSoapParser().getNodeFromDoc(document,
                SoapConstants.BODY_PATH+ROOT_NODE);

        String folio = getSoapParser().getValueFromNode(node,
                "./*[local-name()='folio']/text()");

        String amount = getSoapParser().getValueFromNode(node,
                "./*[local-name()='amount']/text()");

        String date = getSoapParser().getValueFromNode(node,
                "./*[local-name()='date']/text()");

        CustomerPaymentReceiptData receiptData = new CustomerPaymentReceiptData();
        receiptData.setFolio(GeneralUtil.convertOrNull(folio,Long.class));
        receiptData.setAmount(GeneralUtil.convertOrNull(amount,Double.class));
        receiptData.setDate(date);

        return Mono.just(getJsonMapper().writeValueAsString(ResponseData.of(receiptData)));
    }
}
