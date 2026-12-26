package com.kyc.gateway.rewrites;

import com.kyc.core.constants.SoapConstants;
import com.kyc.core.http.AbstractSoapToJsonResponseConverter;
import com.kyc.core.model.web.ResponseData;
import com.kyc.core.soap.SoapParser;
import com.kyc.core.util.GeneralUtil;
import com.kyc.gateway.model.CustomerPaymentData;
import org.jspecify.annotations.Nullable;
import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.web.server.ServerWebExchange;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import javax.xml.xpath.XPathExpressionException;

public class GetPaymentRespRewrite extends AbstractSoapToJsonResponseConverter implements RewriteFunction<String, String> {

    private static final String ROOT_NODE = "/*[local-name()='GetPaymentResponse']/*[local-name()='payment']";

    public GetPaymentRespRewrite(JsonMapper jsonMapper, SoapParser soapParser) {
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

        CustomerPaymentData  paymentData = new CustomerPaymentData();

        String idBill = getSoapParser().getValueFromNode(node,
                "./*[local-name()='bill']/text()");

        String folio = getSoapParser().getValueFromNode(node,
                "./*[local-name()='folio']/text()");

        String channel = getSoapParser().getValueFromNode(node,
                "./*[local-name()='channel']/text()");

        String amount = getSoapParser().getValueFromNode(node,
                "./*[local-name()='amount']/text()");

        String method = getSoapParser().getValueFromNode(node,
                "./*[local-name()='method']/text()");

        String card = getSoapParser().getValueFromNode(node,
                "./*[local-name()='card']/text()");

        String reference = getSoapParser().getValueFromNode(node,
                "./*[local-name()='reference']/text()");

        String status = getSoapParser().getValueFromNode(node,
                "./*[local-name()='status']/text()");

        String date = getSoapParser().getValueFromNode(node,
                "./*[local-name()='date']/text()");

        String office = getSoapParser().getValueFromNode(node,
                "./*[local-name()='office']/text()");

        paymentData.setBill(GeneralUtil.convertOrNull(idBill,Long.class));
        paymentData.setFolio(GeneralUtil.convertOrNull(folio,Long.class));
        paymentData.setChannel(channel);
        paymentData.setAmount(GeneralUtil.convertOrNull(amount,Double.class));
        paymentData.setMethod(method);
        paymentData.setCard(card);
        paymentData.setReference(reference);
        paymentData.setStatus(status);
        paymentData.setDate(date);
        paymentData.setOffice(office);

        return Mono.just(getJsonMapper().writeValueAsString(ResponseData.of(paymentData)));
    }
}
