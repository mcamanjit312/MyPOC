// oms/SterlingOmsClient.java (Complete enhanced version)
package com.sterling.agent.oms;

import com.sterling.agent.cache.EnhancedOrderCache;
import com.sterling.agent.events.OrderEventPublisher;
import com.sterling.agent.oms.model.*;
import com.sterling.agent.state.OrderEvent;
import com.sterling.agent.state.OrderStateMachine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class SterlingOmsClient {

    private static final Logger log = LoggerFactory.getLogger(SterlingOmsClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String username;
    private final String password;
    
    // New dependencies for Phase 1
    private final EnhancedOrderCache enhancedOrderCache;
    //private final OrderEventPublisher orderEventPublisher;
    //private final OrderStateMachine orderStateMachine;

    public SterlingOmsClient(
            @Value("${sterling.oms.base-url}") String baseUrl,
            @Value("${sterling.oms.username:}") String username,
            @Value("${sterling.oms.password:}") String password,
            EnhancedOrderCache enhancedOrderCache) {
        this.baseUrl = baseUrl;
        this.username = username;
        this.password = password;
        this.enhancedOrderCache = enhancedOrderCache;
        //this.orderEventPublisher = orderEventPublisher;
        //this.orderStateMachine = orderStateMachine;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Fetch the full order including all lines, items, and statuses.
     * Uses cache to avoid repeated API calls for the same order.
     */
    public SterlingOrder getFullOrder(String orderNo) {
        // Check cache first
        SterlingOrder cachedOrder = enhancedOrderCache.get(orderNo);
        if (cachedOrder != null) {
            log.info("Returning cached order: {}", orderNo);
            return cachedOrder;
        }
        
        log.info("Cache miss for order: {}, calling Sterling API", orderNo);
        
        // Input XML – service handles the template internally
        String xml = "<Order OrderNo=\"" + sanitize(orderNo) + "\"/>";
        log.debug("→ CromaGetOrderList_AI input XML: {}", xml);

        try {
            String responseXml = callSterling("CromaGetOrderList_AI", xml);
            //String responseXml = callSterling("getOrderList", xml);
            log.debug("← CromaGetOrderList_AI response received");
            SterlingOrder order = parseOrderFromXml(responseXml);
            
            // Store in cache if order was found
            if (order != null) {
                enhancedOrderCache.put(orderNo, order);
                
                // Publish event for state machine
                //orderEventPublisher.publishOrderCreated(orderNo, "SYSTEM");
                
                // Update state machine
                /*try {
                    if (orderStateMachine.canTransition(orderNo, OrderEvent.ORDER_PLACED)) {
                        orderStateMachine.transition(orderNo, OrderEvent.ORDER_PLACED, 
                            Map.of("source", "SterlingOMS", "orderData", order));
                    }
                } catch (Exception e) {
                    log.warn("Failed to update state for order: {}", orderNo, e);
                }
                */
            }
            
            return order;

        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Order not found: {}", orderNo);
            return null;
        } catch (HttpClientErrorException.BadRequest e) {
            log.error("Bad request for {}: {}", orderNo, e.getResponseBodyAsString());
            throw new RuntimeException(
                "Sterling OMS rejected request for order " + orderNo +
                ". Please verify the order number.", e);
        } catch (Exception e) {
            log.error("Error calling CromaGetOrderList_AI for {}: {}", orderNo, e.getMessage(), e);
            throw new RuntimeException(
                "Unable to reach Sterling OMS. Please try again shortly.", e);
        }
    }

    /**
     * Get a specific line by PrimeLineNo.
     * Uses cached order if available.
     */
    public SterlingOrderLine getOrderLine(String orderNo, int lineNumber) {
        SterlingOrder order = getFullOrder(orderNo);
        if (order == null || order.getOrderLines() == null) return null;

        return order.getOrderLines().stream()
                .filter(l -> String.valueOf(lineNumber).equals(l.getPrimeLineNo()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Get a specific line by ItemID.
     * Uses cached order if available.
     */
    public SterlingOrderLine getOrderLineByItemId(String orderNo, String itemId) {
        SterlingOrder order = getFullOrder(orderNo);
        if (order == null || order.getOrderLines() == null) return null;

        return order.getOrderLines().stream()
                .filter(l -> l.getItem() != null
                          && itemId.equalsIgnoreCase(l.getItem().getItemId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Force refresh an order (bypass cache)
     */
    public SterlingOrder refreshOrder(String orderNo) {
        log.info("Force refreshing order: {}", orderNo);
        enhancedOrderCache.evict(orderNo);
        return getFullOrder(orderNo);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // XML Parser – maps DOM nodes to model objects
    // ─────────────────────────────────────────────────────────────────────────

    private SterlingOrder parseOrderFromXml(String xmlString) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(new ByteArrayInputStream(xmlString.getBytes(StandardCharsets.UTF_8)));

        NodeList orderNodes = doc.getElementsByTagName("Order");
        if (orderNodes.getLength() == 0) {
            log.warn("No <Order> element found in response");
            return null;
        }

        Element orderEl = (Element) orderNodes.item(0);
        SterlingOrder order = new SterlingOrder();

        order.setOrderNo(attr(orderEl, "OrderNo"));
        order.setOrderHeaderKey(attr(orderEl, "OrderHeaderKey"));
        order.setOrderDate(attr(orderEl, "OrderDate"));
        order.setOrderType(attr(orderEl, "OrderType"));
        order.setDocumentType(attr(orderEl, "DocumentType"));
        order.setEnterpriseCode(attr(orderEl, "EnterpriseCode"));
        order.setSellerOrganizationCode(attr(orderEl, "SellerOrganizationCode"));
        order.setStatus(attr(orderEl, "Status"));
        order.setMinOrderStatusDesc(attr(orderEl, "MinOrderStatusDesc"));
        order.setMaxOrderStatusDesc(attr(orderEl, "MaxOrderStatusDesc"));
        order.setPaymentStatus(attr(orderEl, "PaymentStatus"));
        order.setHoldFlag(attr(orderEl, "HoldFlag"));
        order.setHoldReasonCode(attr(orderEl, "HoldReasonCode"));
        order.setEntryType(attr(orderEl, "EntryType"));
        order.setOriginalTotalAmount(attr(orderEl, "OriginalTotalAmount"));
        order.setSourcingClassification(attr(orderEl, "SourcingClassification"));

        // Totals
        NodeList overallTotalsNodes = orderEl.getElementsByTagName("OverallTotals");
        if (overallTotalsNodes.getLength() > 0) {
            Element totEl = (Element) overallTotalsNodes.item(0);
            SterlingTotals totals = new SterlingTotals();
            totals.setGrandTotal(attr(totEl, "GrandTotal"));
            totals.setLineSubTotal(attr(totEl, "LineSubTotal"));
            totals.setGrandTax(attr(totEl, "GrandTax"));
            totals.setGrandCharges(attr(totEl, "GrandCharges"));
            totals.setGrandDiscount(attr(totEl, "GrandDiscount"));
            order.setOverallTotals(totals);
        }

        // OrderLines
        List<SterlingOrderLine> lines = new ArrayList<>();
        NodeList orderLineNodes = orderEl.getElementsByTagName("OrderLine");
        for (int i = 0; i < orderLineNodes.getLength(); i++) {
            Element lineEl = (Element) orderLineNodes.item(i);
            lines.add(parseOrderLine(lineEl));
        }
        order.setOrderLines(lines);

        log.info("Parsed order {} with {} lines", order.getOrderNo(), lines.size());
        return order;
    }

    private SterlingOrderLine parseOrderLine(Element lineEl) {
        SterlingOrderLine line = new SterlingOrderLine();

        line.setPrimeLineNo(attr(lineEl, "PrimeLineNo"));
        line.setSubLineNo(attr(lineEl, "SubLineNo"));
        line.setOrderLineKey(attr(lineEl, "OrderLineKey"));
        line.setOrderedQty(attr(lineEl, "OrderedQty"));
        line.setShippedQty(attr(lineEl, "ShippedQuantity"));
        line.setFillQuantity(attr(lineEl, "FillQuantity"));
        line.setUnitOfMeasure(attr(lineEl, "OrderingUOM"));
        line.setDeliveryMethod(attr(lineEl, "DeliveryMethod"));
        line.setFulfillmentType(attr(lineEl, "FulfillmentType"));
        line.setReqDeliveryDate(attr(lineEl, "ReqDeliveryDate"));
        line.setEarliestDeliveryDate(attr(lineEl, "EarliestDeliveryDate"));
        line.setCarrierServiceCode(attr(lineEl, "CarrierServiceCode"));
        line.setScac(attr(lineEl, "SCAC"));
        line.setShipNode(attr(lineEl, "ShipNode"));
        line.setHoldFlag(attr(lineEl, "HoldFlag"));
        line.setItemGroupCode(attr(lineEl, "ItemGroupCode"));

        // Item
        NodeList itemNodes = lineEl.getElementsByTagName("Item");
        if (itemNodes.getLength() > 0) {
            Element itemEl = (Element) itemNodes.item(0);
            SterlingItem item = new SterlingItem();
            item.setItemId(attr(itemEl, "ItemID"));
            item.setItemDesc(attr(itemEl, "ItemDesc"));
            item.setItemShortDesc(attr(itemEl, "ItemShortDesc"));
            item.setUnitOfMeasure(attr(itemEl, "UnitOfMeasure"));
            item.setItemWeight(attr(itemEl, "ItemWeight"));
            item.setItemWeightUOM(attr(itemEl, "ItemWeightUOM"));
            line.setItem(item);
        }

        // OrderStatuses
        List<SterlingLineStatus> statuses = new ArrayList<>();
        NodeList statusNodes = lineEl.getElementsByTagName("OrderStatus");
        for (int i = 0; i < statusNodes.getLength(); i++) {
            Element statusEl = (Element) statusNodes.item(i);
            SterlingLineStatus s = new SterlingLineStatus();
            s.setStatus(attr(statusEl, "Status"));
            s.setStatusDate(attr(statusEl, "StatusDate"));
            s.setStatusQty(attr(statusEl, "StatusQty"));
            s.setExpectedShipmentDate(attr(statusEl, "ExpectedShipmentDate"));
            statuses.add(s);
        }
        line.setAllStatuses(statuses);

        return line;
    }

    private String callSterling(String serviceName, String xmlBody) {
        String url = baseUrl + "/" + serviceName;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_XML);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_XML));

        if (username != null && !username.isBlank()) {
            String encoded = Base64.getEncoder()
                    .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
            headers.set(HttpHeaders.AUTHORIZATION, "Basic " + encoded);
        }

        HttpEntity<String> request = new HttpEntity<>(xmlBody, headers);
        log.info("Calling Sterling OMS: POST {}", url);

        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.POST, request, String.class);

        if (response.getStatusCode() != HttpStatus.OK) {
            throw new RuntimeException("Sterling OMS returned HTTP " + response.getStatusCode());
        }
        return response.getBody();
    }

    private String attr(Element el, String name) {
        String val = el.getAttribute(name);
        return (val == null) ? "" : val;
    }

    private String sanitize(String value) {
        if (value == null) return "";
        return value.replaceAll("[<>&\"']", "");
    }
}