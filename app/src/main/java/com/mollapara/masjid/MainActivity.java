package com.mollapara.masjid;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;

    private static final String HOME_URL = "https://mollapara-jumma-masjid.pages.dev";
    private static final String WA_NUMBER = "919854158804";
    private static final String MAIL_TO = "noorcommunityservice1@gmail.com";
    private static final String PHONE_TEL = "+919854158804";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageView logoView = findViewById(R.id.ivHeaderLogo);
        logoView.setImageResource(R.drawable.masjid_logo);

        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        webView = findViewById(R.id.webView);

        ImageButton btnRefresh = findViewById(R.id.btnRefresh);
        Button btnWhatsApp = findViewById(R.id.btnWhatsApp);
        Button btnEmail = findViewById(R.id.btnEmail);
        Button btnCall = findViewById(R.id.btnCall);

        btnRefresh.setOnClickListener(v -> webView.reload());
        swipeRefresh.setOnRefreshListener(() -> webView.reload());
        btnWhatsApp.setOnClickListener(v -> openWhatsApp(WA_NUMBER));
        btnEmail.setOnClickListener(v -> openEmail(MAIL_TO));
        btnCall.setOnClickListener(v -> openDialer(PHONE_TEL));

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                }
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl().toString());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    swipeRefresh.setRefreshing(false);
                    progressBar.setVisibility(View.GONE);
                    String failing = request.getUrl().toString();
                    if (failing.startsWith("http")) {
                        String offlineHtml = "<html><body style='font-family:sans-serif;background:#FCF9F2;color:#132219;text-align:center;padding:40px;'>"
                                + "<h2 style='color:#074C30;'>Mollapara Jumma Masjid</h2>"
                                + "<p>Internet connection check karein aur Refresh dabayein.</p>"
                                + "<p><b>WhatsApp:</b> +91 9854158804<br><b>Email:</b> " + MAIL_TO + "</p>"
                                + "</body></html>";
                        view.loadDataWithBaseURL(null, offlineHtml, "text/html", "UTF-8", null);
                    }
                }
            }
        });

        webView.loadUrl(HOME_URL);
    }

    private boolean handleUrl(String url) {
        if (url == null || url.isEmpty()) return false;

        if (url.startsWith("whatsapp://") || url.contains("wa.me") || url.contains("api.whatsapp.com")) {
            Uri uri = Uri.parse(url);
            String phone = uri.getQueryParameter("phone");
            if (phone == null || phone.isEmpty()) {
                String[] parts = url.split("wa\\.me/");
                if (parts.length > 1) phone = parts[1].split("[?&]")[0];
            }
            String digits = (phone != null) ? phone.replaceAll("[^0-9]", "") : "";
            openWhatsApp(digits.isEmpty() ? WA_NUMBER : digits);
            return true;
        }

        if (url.startsWith("mailto:")) {
            String email = url.replaceFirst("(?i)^mailto:", "").split("\\?")[0].replace("gmai.com", "gmail.com");
            openEmail(email.isEmpty() ? MAIL_TO : email);
            return true;
        }

        if (url.startsWith("tel:")) {
            openDialer(url.replaceFirst("(?i)^tel:", ""));
            return true;
        }

        if (url.startsWith("http://") || url.startsWith("https://")) {
            return false;
        }

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Link open nahi ho saka", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    private void openWhatsApp(String digits) {
        String waUrl = "https://wa.me/" + digits;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(waUrl));
            intent.setPackage("com.whatsapp");
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, "WhatsApp install nahi hai", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openEmail(String email) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Email", email));
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email));
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            String gmailUrl = "https://mail.google.com/mail/?view=cm&fs=1&to=" + Uri.encode(email);
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(gmailUrl)));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, "Email copied: " + email, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void openDialer(String number) {
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + number)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Dialer available nahi hai", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
