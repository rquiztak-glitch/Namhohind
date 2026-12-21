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
import android.webkit.JavascriptInterface;
import android.widget.TextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.AlphaAnimation;
import android.view.animation.ScaleAnimation;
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

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.namhohind_launcher);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(142), dp(142));
        logoParams.bottomMargin = dp(18);
        splash.addView(logo, logoParams);

        TextView brand = new TextView(this);
        brand.setText("Namhohind");
        brand.setTextSize(38);
        brand.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        brand.setTextColor(0xFF102B59);
        brand.setGravity(android.view.Gravity.CENTER);
        splash.addView(brand, new LinearLayout.LayoutParams(-1, -2));

        TextView tagline = new TextView(this);
        tagline.setText("LEARN  •  PRACTICE  •  SUCCEED");
        tagline.setTextSize(12);
        tagline.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        tagline.setTextColor(0xFF6C7C99);
        tagline.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(12);
        splash.addView(tagline, tp);

        setContentView(splash);

        AnimationSet entrance = new AnimationSet(true);
        AlphaAnimation fade = new AlphaAnimation(0.25f, 1.0f);
        fade.setDuration(950);
        ScaleAnimation scale = new ScaleAnimation(0.82f, 1.0f, 0.82f, 1.0f,
            Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        scale.setDuration(950);
        entrance.addAnimation(fade);
        entrance.addAnimation(scale);
        logo.startAnimation(entrance);

        AlphaAnimation breathe = new AlphaAnimation(0.82f, 1.0f);
        breathe.setDuration(850);
        breathe.setRepeatMode(Animation.REVERSE);
        breathe.setRepeatCount(2);
        brand.startAnimation(breathe);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (getPreferences(MODE_PRIVATE).getBoolean("app_lock_enabled", false)
                    || getPreferences(MODE_PRIVATE).getBoolean("app_lock_setup_pending", false)) showAppUnlock();
            else openApp();
        }, 3200);
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class AppLockBridge {
        @JavascriptInterface
        public void showDeviceSecuritySetup(String userName) {
            runOnUiThread(() -> {
                if (!getPreferences(MODE_PRIVATE).getBoolean("app_lock_enabled", false)) {
                    getPreferences(MODE_PRIVATE).edit()
                        .putBoolean("app_lock_setup_pending", true)
                        .putString("app_user_name", userName == null ? "User" : userName)
                        .apply();
                    showDeviceSecurityScreen(userName, true);
                }
            });
        }
    }

    private void showAppUnlock() {
        String userName = getPreferences(MODE_PRIVATE).getString("app_user_name", "User");
        showDeviceSecurityScreen(userName, false);
    }

    private void showDeviceSecurityScreen(String userName, boolean setup) {
        final int[] selectedMethod = {-1}; // 0 = biometric, 1 = device screen lock
        final int navy = 0xFF102B59;
        final int muted = 0xFF536078;
        final int blue = 0xFF168BCE;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(24));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xFFE5F8FF, 0xFFFFFFFF}));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.namhohind_launcher);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(dp(92), dp(92));
        logoParams.bottomMargin = dp(8);
        page.addView(logo, logoParams);

        TextView brand = new TextView(this);
        brand.setText("Namhohind");
        brand.setTextSize(29);
        brand.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        brand.setTextColor(navy);
        brand.setGravity(android.view.Gravity.CENTER);
        page.addView(brand, new LinearLayout.LayoutParams(-1, -2));

        TextView heading = new TextView(this);
        heading.setText(setup ? "Set up device security" : "Secure login");
        heading.setTextSize(25);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setTextColor(0xFF34405B);
        heading.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(42);
        page.addView(heading, hp);

        TextView welcome = new TextView(this);
        welcome.setText("Welcome " + ((userName == null || userName.trim().isEmpty()) ? "User" : userName.trim()) + "!");
        welcome.setTextSize(20);
        welcome.setTextColor(muted);
        welcome.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
        wp.topMargin = dp(18);
        page.addView(welcome, wp);

        TextView explanation = new TextView(this);
        explanation.setText("Choose how you want to verify with your phone's existing security. No Namhohind PIN is needed.");
        explanation.setTextSize(15);
        explanation.setTextColor(muted);
        explanation.setGravity(android.view.Gravity.CENTER);
        explanation.setPadding(dp(8), dp(22), dp(8), dp(18));
        page.addView(explanation, new LinearLayout.LayoutParams(-1, -2));

        TextView biometricOption = new TextView(this);
        biometricOption.setText("  ◉     Fingerprint / Face\n         Use the biometric supported by your phone");
        biometricOption.setTextSize(16);
        biometricOption.setTextColor(navy);
        biometricOption.setGravity(android.view.Gravity.CENTER_VERTICAL);
        biometricOption.setPadding(dp(18), dp(15), dp(14), dp(15));

        TextView screenLockOption = new TextView(this);
        screenLockOption.setText("  ▦     Phone Screen Lock\n         Use your existing PIN, pattern or password");
        screenLockOption.setTextSize(16);
        screenLockOption.setTextColor(navy);
        screenLockOption.setGravity(android.view.Gravity.CENTER_VERTICAL);
        screenLockOption.setPadding(dp(18), dp(15), dp(14), dp(15));

        GradientDrawable unselected = new GradientDrawable();
        unselected.setColor(0xFFFFFFFF);
        unselected.setCornerRadius(dp(16));
        unselected.setStroke(dp(1), 0xFFB9D8E8);
        GradientDrawable selected = new GradientDrawable();
        selected.setColor(0xFFE8F5FF);
        selected.setCornerRadius(dp(16));
        selected.setStroke(dp(2), blue);
        LinearLayout.LayoutParams optionParams = new LinearLayout.LayoutParams(-1, dp(82));
        optionParams.bottomMargin = dp(12);
        page.addView(biometricOption, optionParams);
        LinearLayout.LayoutParams lockParams = new LinearLayout.LayoutParams(-1, dp(82));
        page.addView(screenLockOption, lockParams);
        biometricOption.setBackground(unselected);
        screenLockOption.setBackground(unselected);

        Button continueButton = new Button(this);
        continueButton.setText(setup ? "Continue" : "Unlock Namhohind");
        continueButton.setAllCaps(false);
        continueButton.setTextSize(16);
        continueButton.setEnabled(false);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(54));
        bp.topMargin = dp(26);
        page.addView(continueButton, bp);

        TextView status = new TextView(this);
        status.setText("Your phone verifies your identity securely. Namhohind does not receive or store your biometric or screen-lock credentials.");
        status.setTextSize(13);
        status.setTextColor(0xFF6C7890);
        status.setGravity(android.view.Gravity.CENTER);
        status.setPadding(dp(4), dp(20), dp(4), 0);
        page.addView(status, new LinearLayout.LayoutParams(-1, -2));
        setContentView(page);

        android.view.View.OnClickListener chooseBiometric = v -> {
            selectedMethod[0] = 0;
            biometricOption.setBackground(selected);
            screenLockOption.setBackground(unselected);
            continueButton.setEnabled(true);
            status.setText("Selected: your phone's supported fingerprint or face biometric. Your phone controls which biometric is presented.");
        };
        android.view.View.OnClickListener chooseScreenLock = v -> {
            selectedMethod[0] = 1;
            screenLockOption.setBackground(selected);
            biometricOption.setBackground(unselected);
            continueButton.setEnabled(true);
            status.setText("Selected: your phone's existing screen-lock PIN, pattern or password.");
        };
        biometricOption.setOnClickListener(chooseBiometric);
        screenLockOption.setOnClickListener(chooseScreenLock);

        continueButton.setOnClickListener(v -> {
            if (selectedMethod[0] < 0) {
                status.setText("Please choose a security method to continue.");
                return;
            }
            int authenticators = selectedMethod[0] == 0
                ? BiometricManager.Authenticators.BIOMETRIC_STRONG
                : BiometricManager.Authenticators.DEVICE_CREDENTIAL;
            BiometricManager manager = BiometricManager.from(this);
            int availability = manager.canAuthenticate(authenticators);
            if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
                status.setText(selectedMethod[0] == 0
                    ? "A supported biometric is not available or enrolled on this phone. Please choose Phone Screen Lock."
                    : "A phone screen lock is not set up or available. Set a PIN, pattern or password in Android Settings, then try again.");
                return;
            }

            continueButton.setEnabled(false);
            Executor executor = ContextCompat.getMainExecutor(this);
            BiometricPrompt prompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        getPreferences(MODE_PRIVATE).edit()
                            .putBoolean("app_lock_enabled", true)
                            .putBoolean("app_lock_setup_pending", false)
                            .putString("app_user_name", userName == null ? "User" : userName)
                            .apply();
                        openApp();
                    }
                    @Override public void onAuthenticationError(int errorCode, CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        status.setText("Verification not completed: " + errString + ". Choose a method and try again.");
                        continueButton.setEnabled(true);
                    }
                });
            BiometricPrompt.PromptInfo.Builder builder = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(setup ? "Enable Namhohind security" : "Unlock Namhohind")
                .setSubtitle(selectedMethod[0] == 0 ? "Verify with your phone biometric" : "Verify with your phone screen lock")
                .setAllowedAuthenticators(authenticators);
            prompt.authenticate(builder.build());
        });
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

        webView.addJavascriptInterface(new AppLockBridge(), "NamhohindDeviceLock");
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
