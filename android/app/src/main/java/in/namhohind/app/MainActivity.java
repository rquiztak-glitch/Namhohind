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
import android.os.Handler;
import android.os.Looper;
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
        showSplash();

    }

    private void showSplash() {
        LinearLayout splash = new LinearLayout(this);
        splash.setOrientation(LinearLayout.VERTICAL);
        splash.setGravity(android.view.Gravity.CENTER);
        splash.setBackgroundColor(Color.WHITE);

        TextView logo = new TextView(this);
        logo.setText("Namhohind");
        logo.setTextSize(42);
        logo.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        logo.setTextColor(0xFF102B59);
        logo.setGravity(android.view.Gravity.CENTER);
        splash.addView(logo, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView tagline = new TextView(this);
        tagline.setText("LEARN  •  PRACTICE  •  SUCCEED");
        tagline.setTextSize(11);
        tagline.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        tagline.setTextColor(0xFF6C7C99);
        tagline.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(12);
        splash.addView(tagline, tp);

        setContentView(splash);
        new Handler(Looper.getMainLooper()).postDelayed(this::openApp, 900);
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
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
