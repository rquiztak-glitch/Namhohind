package in.namhohind.app;

import androidx.fragment.app.FragmentActivity;
import androidx.biometric.BiometricPrompt;
import androidx.biometric.BiometricManager;
import androidx.core.content.ContextCompat;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.concurrent.Executor;

// Native app lock uses fingerprint or the device PIN / pattern.
public class MainActivity extends FragmentActivity {
    private WebView webView;
    private String pendingAuthCallback;
    private int callbackAttempts;
    private static final String HOME = "https://rquiztak-glitch.github.io/Namhohind/";
    private static final String AUTH_SCHEME = "namhohind";

    private boolean isTrustedHost(String host) {
        if (host == null) return false;
        return host.equals("rquiztak-glitch.github.io")
            || host.equals("google.com") || host.endsWith(".google.com")
            || host.equals("gstatic.com") || host.endsWith(".gstatic.com")
            || host.equals("googleusercontent.com") || host.endsWith(".googleusercontent.com")
            || host.equals("supabase.co") || host.endsWith(".supabase.co");
    }

    private void acceptCallback(Intent intent) {
        if (intent == null || intent.getData() == null) return;
        Uri uri = intent.getData();
        if (AUTH_SCHEME.equals(uri.getScheme()) && "auth".equals(uri.getHost())
                && "/callback".equals(uri.getPath())) {
            pendingAuthCallback = uri.toString();
            callbackAttempts = 0;
            deliverPendingCallback();
        }
    }

    private void deliverPendingCallback() {
        if (webView == null || pendingAuthCallback == null) return;
        final String callback = pendingAuthCallback;
        String jsValue = org.json.JSONObject.quote(callback);
        webView.evaluateJavascript(
            "(function(){if(typeof handleNativeGoogleCallback==='function'){handleNativeGoogleCallback("
                + jsValue + ");return true;}return false;})()",
            value -> {
                if ("true".equals(value) && callback.equals(pendingAuthCallback)) {
                    pendingAuthCallback = null;
                } else if (pendingAuthCallback != null && callbackAttempts++ < 40) {
                    webView.postDelayed(this::deliverPendingCallback, 250);
                }
            }
        );
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
            | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(0xFF102B59);
        window.setNavigationBarColor(0xFF102B59);
        window.getDecorView().setSystemUiVisibility(0);
        if (getPreferences(MODE_PRIVATE).getBoolean("app_lock_enabled", false)) {
            showAppUnlock();
        } else {
            showLockConsent();
        }
    }

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable rounded(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke); return d;
    }
    private void showLockConsent() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setGravity(android.view.Gravity.CENTER);
        root.setPadding(dp(24), dp(30), dp(24), dp(30));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xFFEAF2FF, 0xFFFFFFFF, 0xFFFFF3E8}));
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL); card.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(24), dp(30), dp(24), dp(26));
        card.setBackground(rounded(Color.WHITE, 26, 0xFFE2EAF7)); card.setElevation(dp(8));
        TextView mark = new TextView(this); mark.setText("N"); mark.setTextSize(34);
        mark.setTypeface(Typeface.DEFAULT, Typeface.BOLD); mark.setTextColor(Color.WHITE);
        mark.setGravity(android.view.Gravity.CENTER); mark.setBackground(rounded(0xFF174782, 18, 0));
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(66), dp(66)); mp.bottomMargin = dp(18);
        card.addView(mark, mp);
        TextView title = new TextView(this); title.setText("Secure your Namhohind app");
        title.setTextSize(23); title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(0xFF102B59); title.setGravity(android.view.Gravity.CENTER); card.addView(title);
        TextView message = new TextView(this);
        message.setText("Would you like to protect the app with your fingerprint or your phone's PIN / pattern?\n\nYou can choose “Not now” and use Namhohind without app lock.");
        message.setTextSize(16); message.setTextColor(0xFF526078); message.setGravity(android.view.Gravity.CENTER);
        message.setLineSpacing(dp(3), 1.0f);
        LinearLayout.LayoutParams msgp = new LinearLayout.LayoutParams(-1, -2);
        msgp.topMargin = dp(16); msgp.bottomMargin = dp(24); card.addView(message, msgp);
        Button enable = new Button(this); enable.setText("Enable fingerprint / screen lock");
        enable.setAllCaps(false); enable.setTextSize(15); enable.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        enable.setTextColor(Color.WHITE); enable.setBackground(rounded(0xFF1769D2, 16, 0));
        enable.setOnClickListener(v -> { getPreferences(MODE_PRIVATE).edit().putBoolean("app_lock_enabled", true).apply(); showAppUnlock(); });
        card.addView(enable, new LinearLayout.LayoutParams(-1, dp(54)));
        Button later = new Button(this); later.setText("Not now — open Namhohind");
        later.setAllCaps(false); later.setTextSize(14); later.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        later.setTextColor(0xFF174782); later.setBackground(rounded(0xFFF1F5FC, 16, 0xFFDCE6F5));
        later.setOnClickListener(v -> openApp());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(52)); lp.topMargin = dp(10);
        card.addView(later, lp);
        root.addView(card, new LinearLayout.LayoutParams(-1, -2)); setContentView(root);
    }

    private void showAppUnlock() {
        TextView message = new TextView(this);
        message.setText("Namhohind\n\nUnlock with fingerprint or your phone screen lock");
        message.setTextSize(18);
        message.setTextColor(0xFF102B59);
        message.setGravity(android.view.Gravity.CENTER);
        message.setPadding(32, 32, 32, 32);
        setContentView(message);

        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt prompt = new BiometricPrompt(this, executor,
            new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    super.onAuthenticationSucceeded(result);
                    openApp();
                }
                @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                    super.onAuthenticationError(errorCode, errString);
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                        message.setText("Namhohind is locked. Please reopen the app and unlock with your fingerprint or phone PIN / pattern.\n\n" + errString);
                    }
                }
            });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Namhohind")
            .setSubtitle("Use fingerprint or your phone screen lock")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build();
        prompt.authenticate(info);
    }

    private void openApp() {
        webView = new WebView(this);
        webView.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        webView.setOnApplyWindowInsetsListener((view, insets) -> {
            int extraTopSpace = (int) (48 * getResources().getDisplayMetrics().density);
            view.setPadding(0, insets.getSystemWindowInsetTop() + extraTopSpace,
                    0, insets.getSystemWindowInsetBottom());
            return insets;
        });
        webView.setFitsSystemWindows(true);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        settings.setUserAgentString(settings.getUserAgentString() + " NamhohindAndroid");
        webView.clearCache(true);
        settings.setAllowFileAccess(false);
        settings.setSupportZoom(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (AUTH_SCHEME.equals(uri.getScheme())) {
                    pendingAuthCallback = uri.toString();
                    callbackAttempts = 0;
                    deliverPendingCallback();
                    return true;
                }
                String host = uri.getHost();
                if (host != null && (host.equals("qrgbwqujgbkknhhvohvs.supabase.co")
                        && uri.getPath() != null && uri.getPath().startsWith("/auth/v1/authorize"))) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (Exception ignored) {
                        // Keep the OAuth attempt visible if no browser can open it.
                    }
                    return true;
                }
                return !isTrustedHost(host);
            }

            @Override public void onPageFinished(WebView view, String url) {
                deliverPendingCallback();
            }
        });

        setContentView(webView);
        webView.loadUrl(HOME + "?app_refresh=" + System.currentTimeMillis());
        acceptCallback(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        acceptCallback(intent);
    }

    @Override protected void onResume() {
        super.onResume();
        deliverPendingCallback();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (webView != null) webView.saveState(out);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
