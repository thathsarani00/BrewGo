package com.brewgo.servlet;

import com.brewgo.util.JsonUtil;
import com.brewgo.util.PayHereUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * POST /api/payhere/hash
 *
 * Requires Firebase Bearer token (handled by AuthFilter).
 *
 * Request body:
 *   { "orderId": 123, "amount": 1500.00, "currency": "LKR" }
 *
 * Response:
 *   { "merchantId": "...", "hash": "..." }
 */
public class PayHereHashServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(PayHereHashServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!PayHereUtil.isConfigured()) {
            JsonUtil.writeError(resp, 503, "PayHere is not configured on this server");
            return;
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = JsonUtil.fromJson(JsonUtil.readBody(req), Map.class);

            if (body == null || !body.containsKey("orderId") || !body.containsKey("amount")) {
                JsonUtil.writeError(resp, 400, "orderId and amount are required");
                return;
            }

            String orderId  = String.valueOf(((Number) body.get("orderId")).intValue());
            double  amount  = ((Number) body.get("amount")).doubleValue();
            String  currency = body.containsKey("currency") ? (String) body.get("currency") : "LKR";

            String hash = PayHereUtil.generateInitHash(orderId, amount, currency);

            LOG.info("[PayHere Hash Debug] merchantId=" + PayHereUtil.MERCHANT_ID
                    + " orderId=" + orderId
                    + " amount=" + amount
                    + " formatted=" + PayHereUtil.formatAmount(amount)
                    + " currency=" + currency
                    + " hash=" + hash
                    + " secretLen=" + (System.getenv("PAYHERE_MERCHANT_SECRET") != null
                                       ? System.getenv("PAYHERE_MERCHANT_SECRET").length() : -1));

            Map<String, String> result = new LinkedHashMap<>();
            result.put("merchantId", PayHereUtil.MERCHANT_ID);
            result.put("hash", hash);
            result.put("currency", currency);
            result.put("formattedAmount", PayHereUtil.formatAmount(amount));

            JsonUtil.writeJson(resp, 200, result);
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, e.getMessage());
        }
    }
}
