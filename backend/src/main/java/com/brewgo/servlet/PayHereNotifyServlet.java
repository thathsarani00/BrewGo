package com.brewgo.servlet;

import com.brewgo.dao.OrderDao;
import com.brewgo.dao.PaymentDao;
import com.brewgo.util.JsonUtil;
import com.brewgo.util.PayHereUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * POST /api/payhere/notify
 *
 * PayHere calls this endpoint after a payment attempt.
 * Auth is skipped via AuthFilter bypass — this is a server-to-server callback.
 *
 * PayHere POST parameters:
 *   merchant_id, order_id, payment_id, payhere_amount,
 *   payhere_currency, status_code, md5sig
 *
 * status_code values: 2=success, 0=pending, -1=cancelled, -2=failed
 *
 * Returns 200 OK to acknowledge receipt (any other code causes PayHere to retry).
 */
public class PayHereNotifyServlet extends HttpServlet {

    private static final Logger log = Logger.getLogger(PayHereNotifyServlet.class.getName());

    private final PaymentDao paymentDao = new PaymentDao();
    private final OrderDao   orderDao   = new OrderDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String merchantId    = req.getParameter("merchant_id");
        String orderId       = req.getParameter("order_id");
        String payherePayId  = req.getParameter("payment_id");
        String payhereAmount = req.getParameter("payhere_amount");
        String payhereCurr   = req.getParameter("payhere_currency");
        String statusCode    = req.getParameter("status_code");
        String md5sig        = req.getParameter("md5sig");

        log.info("PayHere notify – order=" + orderId + " status=" + statusCode + " paymentId=" + payherePayId);

        // Reject if PayHere is not configured
        if (!PayHereUtil.isConfigured()) {
            log.warning("PayHere not configured – ignoring notify");
            resp.setStatus(200); // still 200 so PayHere won't retry indefinitely
            return;
        }

        // Verify merchant ID matches
        if (!PayHereUtil.MERCHANT_ID.equals(merchantId)) {
            log.warning("Merchant ID mismatch in notify – possible spoofing attempt");
            resp.sendError(403, "Merchant ID mismatch");
            return;
        }

        // Verify hash signature
        if (!PayHereUtil.verifyNotifyHash(orderId, payhereAmount, payhereCurr, statusCode, md5sig)) {
            log.warning("Invalid md5sig in PayHere notify – possible spoofing attempt for order=" + orderId);
            resp.sendError(403, "Invalid signature");
            return;
        }

        try {
            int orderIdInt    = Integer.parseInt(orderId);
            int statusCodeInt = Integer.parseInt(statusCode);

            if (statusCodeInt == 2) {
                // Payment successful
                paymentDao.updateStatusWithPayhereId(orderIdInt, "PAID", payherePayId);
                orderDao.updateStatus(orderIdInt, "CONFIRMED", "PAID");
                log.info("Order " + orderId + " marked PAID via PayHere (" + payherePayId + ")");
            } else if (statusCodeInt == -1 || statusCodeInt == -2) {
                // Cancelled or failed
                paymentDao.updateStatus(orderIdInt, "FAILED");
                log.info("Order " + orderId + " payment FAILED (status=" + statusCode + ")");
            }
            // status 0 = pending — no action needed

        } catch (NumberFormatException e) {
            log.warning("Invalid orderId or statusCode in notify: " + e.getMessage());
            resp.sendError(400, "Invalid parameters");
            return;
        } catch (SQLException e) {
            log.severe("DB error processing PayHere notify: " + e.getMessage());
            resp.sendError(500, "Internal error");
            return;
        }

        resp.setStatus(200);
        resp.getWriter().write("OK");
    }
}
