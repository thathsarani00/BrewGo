package com.brewgo.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Hosts the PayHere hosted-checkout page in a WebView.
 *
 * The caller puts payment parameters as Intent extras, this activity builds
 * an auto-submitting HTML form and loads it.  The WebViewClient intercepts
 * the synthetic return / cancel URLs to report the result back via
 * setResult(RESULT_OK / RESULT_CANCELED).
 *
 * Switch CHECKOUT_URL to LIVE_URL before releasing to production.
 */
public class PayHereWebActivity extends AppCompatActivity {

    // Intent extra keys (used by PaymentActivity)
    public static final String EXTRA_MERCHANT_ID = "ph_merchant_id";
    public static final String EXTRA_HASH        = "ph_hash";
    public static final String EXTRA_ORDER_ID    = "ph_order_id";
    public static final String EXTRA_AMOUNT      = "ph_amount";      // formatted, e.g. "1500.00"
    public static final String EXTRA_CURRENCY    = "ph_currency";
    public static final String EXTRA_NOTIFY_URL  = "ph_notify_url";
    public static final String EXTRA_FIRST_NAME  = "ph_first_name";
    public static final String EXTRA_LAST_NAME   = "ph_last_name";
    public static final String EXTRA_EMAIL       = "ph_email";
    public static final String EXTRA_PHONE       = "ph_phone";
    public static final String EXTRA_ADDRESS     = "ph_address";

    // Synthetic URLs — intercepted to signal payment result (never actually loaded)
    static final String RETURN_URL = "https://brewgo.app/payment/success";
    static final String CANCEL_URL = "https://brewgo.app/payment/cancel";

    // Use LIVE_URL in production: https://www.payhere.lk/pay/checkout
    private static final String CHECKOUT_URL = "https://sandbox.payhere.lk/pay/checkout";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WebView webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith(RETURN_URL)) {
                    setResult(RESULT_OK);
                    finish();
                    return true;
                }
                if (url.startsWith(CANCEL_URL)) {
                    setResult(RESULT_CANCELED);
                    finish();
                    return true;
                }
                return false;
            }
        });

        Intent i = getIntent();
        String html = buildFormHtml(
                i.getStringExtra(EXTRA_MERCHANT_ID),
                i.getStringExtra(EXTRA_ORDER_ID),
                i.getStringExtra(EXTRA_AMOUNT),
                i.getStringExtra(EXTRA_CURRENCY),
                i.getStringExtra(EXTRA_HASH),
                i.getStringExtra(EXTRA_NOTIFY_URL),
                i.getStringExtra(EXTRA_FIRST_NAME),
                i.getStringExtra(EXTRA_LAST_NAME),
                i.getStringExtra(EXTRA_EMAIL),
                i.getStringExtra(EXTRA_PHONE),
                i.getStringExtra(EXTRA_ADDRESS)
        );

        webView.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
    }

    private String buildFormHtml(String merchantId, String orderId, String amount, String currency,
                                  String hash, String notifyUrl,
                                  String firstName, String lastName,
                                  String email, String phone, String address) {
        return "<!DOCTYPE html><html><body onload=\"document.getElementById('f').submit()\">" +
               "<form id=\"f\" method=\"post\" action=\"" + CHECKOUT_URL + "\">" +
               hidden("merchant_id",  merchantId) +
               hidden("return_url",   RETURN_URL) +
               hidden("cancel_url",   CANCEL_URL) +
               hidden("notify_url",   notifyUrl) +
               hidden("order_id",     orderId) +
               hidden("items",        "BrewGo Order #" + orderId) +
               hidden("currency",     currency) +
               hidden("amount",       amount) +
               hidden("first_name",   firstName) +
               hidden("last_name",    lastName) +
               hidden("email",        email) +
               hidden("phone",        phone) +
               hidden("address",      address) +
               hidden("city",         "Colombo") +
               hidden("country",      "Sri Lanka") +
               hidden("hash",         hash) +
               "</form></body></html>";
    }

    private static String hidden(String name, String value) {
        return "<input type=\"hidden\" name=\"" + name + "\" value=\"" +
               (value != null ? value.replace("\"", "&quot;") : "") + "\">";
    }
}
