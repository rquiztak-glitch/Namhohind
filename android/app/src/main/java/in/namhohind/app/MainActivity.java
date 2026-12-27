package in.namhohind.app;

import androidx.fragment.app.FragmentActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.biometric.BiometricPrompt;
import androidx.biometric.BiometricManager;
import androidx.core.content.ContextCompat;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.MotionEvent;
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
import android.widget.FrameLayout;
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
    private float backSwipeStartX;
    private float backSwipeStartY;
    private boolean trackingBackSwipe;
    private static final String HOME = "https://namhohind.in/";
    private static final String AUTH_SCHEME = "namhohind";

    private boolean isTrustedHost(String host) {
        if (host == null) return false;
        return host.equals("namhohind.in") || host.equals("www.namhohind.in")
            || host.equals("rquiztak-glitch.github.io")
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
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { navigateBackInApp(); }
        });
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

        TextView slogan = new TextView(this);
        slogan.setText("LEARN  •  PRACTICE  •  SUCCEED");
        slogan.setTextSize(16);
        slogan.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        slogan.setTextColor(0xFF6C7C99);
        slogan.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams sloganParams = new LinearLayout.LayoutParams(-1, -2);
        sloganParams.topMargin = dp(10);
        splash.addView(slogan, sloganParams);

        TextView tagline = new TextView(this);
        tagline.setText("A BHARVANYA ENTERPRISE INITIATIVE");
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
            // Security setup is temporarily disabled; never block app entry on biometric/device-lock setup.
            getPreferences(MODE_PRIVATE).edit()
                .putBoolean("app_lock_enabled", false)
                .putBoolean("app_lock_setup_pending", false)
                .remove("app_auth_mode")
                .apply();
            openApp();
        }, 3200);
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private class ExternalLinkBridge {
        @JavascriptInterface
        public void openExternal(String rawUrl) {
            runOnUiThread(() -> {
                try {
                    Uri uri = Uri.parse(rawUrl);
                    String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
                    String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
                    Intent intent;
                    if ("mailto".equals(scheme)) {
                        intent = new Intent(Intent.ACTION_SENDTO, uri);
                    } else if ("https".equals(scheme) && (host.equals("wa.me")
                            || host.equals("api.whatsapp.com") || host.equals("www.whatsapp.com")
                            || host.equals("whatsapp.com"))) {
                        intent = new Intent(Intent.ACTION_VIEW, uri);
                    } else if ("whatsapp".equals(scheme) || "tel".equals(scheme)
                            || "sms".equals(scheme) || "smsto".equals(scheme)) {
                        intent = new Intent(Intent.ACTION_VIEW, uri);
                    } else {
                        return;
                    }
                    startActivity(intent);
                } catch (Exception e) {
                    new android.app.AlertDialog.Builder(MainActivity.this)
                        .setMessage("WhatsApp or Email app is not available on this device.")
                        .setPositiveButton("OK", null).show();
                }
            });
        }
    }

    private class AppLockBridge {
        @JavascriptInterface
        public void showDeviceSecuritySetup(String userName) {
            // Temporarily disabled: Google sign-in should continue directly into the app.
            getPreferences(MODE_PRIVATE).edit()
                .putBoolean("app_lock_enabled", false)
                .putBoolean("app_lock_setup_pending", false)
                .remove("app_auth_mode")
                .apply();
        }
    }

    private void showAppUnlock() {
        String userName = getPreferences(MODE_PRIVATE).getString("app_user_name", "User");
        int mode = getPreferences(MODE_PRIVATE).getInt("app_auth_mode", 0);
        if (mode == 1 || mode == 2) {
            int auth = mode == 1 ? BiometricManager.Authenticators.BIOMETRIC_WEAK : BiometricManager.Authenticators.DEVICE_CREDENTIAL;
            if (BiometricManager.from(this).canAuthenticate(auth) == BiometricManager.BIOMETRIC_SUCCESS) {
                BiometricPrompt prompt = new BiometricPrompt(this, ContextCompat.getMainExecutor(this), new BiometricPrompt.AuthenticationCallback() {
                    @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) { super.onAuthenticationSucceeded(result); openApp(); }
                    @Override public void onAuthenticationError(int code, CharSequence message) { super.onAuthenticationError(code, message); showDeviceSecurityScreen(userName, false); }
                });
                prompt.authenticate(new BiometricPrompt.PromptInfo.Builder().setTitle("Unlock Namhohind").setSubtitle(mode == 1 ? "Fingerprint or face" : "Phone PIN, pattern or password").setAllowedAuthenticators(auth).build());
                return;
            }
        }
        showDeviceSecurityScreen(userName, true);
    }

    private void showDeviceSecurityScreen(String userName, boolean setup) {
        final int navy = 0xFF102B59;
        final int muted = 0xFF536078;
        final int blue = 0xFF168BCE;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(24), dp(28), dp(24), dp(24));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xFFE5F8FF, 0xFFFFFFFF}));

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.namhohind_launcher);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        page.addView(logo, new LinearLayout.LayoutParams(dp(104), dp(104)));

        TextView brand = new TextView(this);
        brand.setText("Namhohind");
        brand.setTextSize(29);
        brand.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        brand.setTextColor(navy);
        brand.setGravity(android.view.Gravity.CENTER);
        page.addView(brand, new LinearLayout.LayoutParams(-1, -2));

        TextView heading = new TextView(this);
        heading.setText(setup ? "Enable biometric?" : "Secure login");
        heading.setTextSize(24);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setTextColor(0xFF34405B);
        heading.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(58);
        page.addView(heading, hp);

        TextView welcome = new TextView(this);
        welcome.setText("Welcome " + ((userName == null || userName.trim().isEmpty()) ? "User" : userName.trim()) + "!");
        welcome.setTextSize(20);
        welcome.setTextColor(muted);
        welcome.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
        wp.topMargin = dp(30);
        page.addView(welcome, wp);

        TextView icons = new TextView(this);
        icons.setText("  ☺                         ◎");
        icons.setTextSize(48);
        icons.setTextColor(0xFF111111);
        icons.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, dp(100));
        ip.topMargin = dp(48);
        page.addView(icons, ip);

        TextView labels = new TextView(this);
        labels.setText("Face unlock                         Fingerprint");
        labels.setTextSize(14);
        labels.setTextColor(navy);
        labels.setGravity(android.view.Gravity.CENTER);
        page.addView(labels, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout toggleRow = new LinearLayout(this);
        toggleRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        toggleRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView toggleLabel = new TextView(this);
        toggleLabel.setText("Enable biometric");
        toggleLabel.setTextSize(18);
        toggleLabel.setTextColor(navy);
        toggleRow.addView(toggleLabel, new LinearLayout.LayoutParams(0, -2, 1));
        android.widget.Switch biometricSwitch = new android.widget.Switch(this);
        biometricSwitch.setShowText(false);
        toggleRow.addView(biometricSwitch);
        LinearLayout.LayoutParams trp = new LinearLayout.LayoutParams(-1, dp(64));
        trp.topMargin = dp(34);
        page.addView(toggleRow, trp);

        TextView note = new TextView(this);
        note.setText("Use your phone's fingerprint, face or screen lock.");
        note.setTextSize(14);
        note.setTextColor(muted);
        note.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = dp(18);
        page.addView(note, np);

        TextView phoneLock = new TextView(this);
        phoneLock.setText("Use phone PIN / Pattern / Password");
        phoneLock.setTextSize(16);
        phoneLock.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        phoneLock.setTextColor(navy);
        phoneLock.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams phoneParams = new LinearLayout.LayoutParams(-1, dp(54));
        phoneParams.topMargin = dp(8);
        page.addView(phoneLock, phoneParams);
        phoneLock.setOnClickListener(v -> authenticatePhoneCredential(userName));

        TextView differentUser = new TextView(this);
        differentUser.setText("Different User?");
        differentUser.setTextSize(18);
        differentUser.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        differentUser.setTextColor(navy);
        differentUser.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams dup = new LinearLayout.LayoutParams(-1, dp(58));
        dup.topMargin = dp(64);
        page.addView(differentUser, dup);

        setContentView(page);
        biometricSwitch.setOnCheckedChangeListener((button, checked) -> {
            if (!checked) return;
            BiometricManager manager = BiometricManager.from(this);
            int authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG
                | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
            if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
                biometricSwitch.setOnCheckedChangeListener(null);
                biometricSwitch.setChecked(false);
                biometricSwitch.setOnCheckedChangeListener((b, value) -> {
                    if (value) startDeviceAuthentication(userName, setup, biometricSwitch);
                });
                note.setText("Set up a phone screen lock or supported biometric in Android Settings.");
                return;
            }
            startDeviceAuthentication(userName, setup, biometricSwitch);
        });
        differentUser.setText("Different User?  ·  Logout");
        differentUser.setOnClickListener(v -> {
            if (webView != null) {
                webView.evaluateJavascript("(async function(){if(typeof signOut==='function'){await signOut();}})()", value -> {
                    getPreferences(MODE_PRIVATE).edit().clear().apply();
                    openApp();
                });
            } else {
                getPreferences(MODE_PRIVATE).edit().clear().apply();
                openApp();
            }
        });
    }

    private void authenticatePhoneCredential(String userName) {
        int auth = BiometricManager.Authenticators.DEVICE_CREDENTIAL;
        if (BiometricManager.from(this).canAuthenticate(auth) != BiometricManager.BIOMETRIC_SUCCESS) return;
        BiometricPrompt prompt = new BiometricPrompt(this, ContextCompat.getMainExecutor(this), new BiometricPrompt.AuthenticationCallback() {
            @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                getPreferences(MODE_PRIVATE).edit().putBoolean("app_lock_enabled", true)
                    .putBoolean("app_lock_setup_pending", false).putInt("app_auth_mode", 2)
                    .putString("app_user_name", userName == null ? "User" : userName).apply();
                openApp();
            }
        });
        prompt.authenticate(new BiometricPrompt.PromptInfo.Builder().setTitle("Secure Namhohind")
            .setSubtitle("Use phone PIN, pattern or password").setAllowedAuthenticators(auth).build());
    }

    private void startDeviceAuthentication(String userName, boolean setup, android.widget.Switch biometricSwitch) {
        biometricSwitch.setEnabled(false);
        int authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG
            | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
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
                    biometricSwitch.setEnabled(true);
                    biometricSwitch.setOnCheckedChangeListener(null);
                    biometricSwitch.setChecked(false);
                    biometricSwitch.setOnCheckedChangeListener((button, checked) -> {
                        if (checked) startDeviceAuthentication(userName, setup, biometricSwitch);
                    });
                }
            });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
            .setTitle(setup ? "Enable Namhohind security" : "Unlock Namhohind")
            .setSubtitle("Verify with your phone's biometric or screen lock")
            .setAllowedAuthenticators(authenticators)
            .build();
        prompt.authenticate(info);
    }

    private void openApp() {
        // Keep the WebView viewport physically inside Android's system bars.
        // Applying insets as WebView padding is not sufficient for CSS fixed-position
        // CBT screens: fixed elements can still render behind the status/navigation bars.
        FrameLayout appRoot = new FrameLayout(this);
        appRoot.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        webView = new WebView(this);
        FrameLayout.LayoutParams webParams = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        appRoot.addView(webView, webParams);
        appRoot.setOnApplyWindowInsetsListener((view, insets) -> {
            ViewGroup.MarginLayoutParams params =
                (ViewGroup.MarginLayoutParams) webView.getLayoutParams();
            params.topMargin = insets.getSystemWindowInsetTop();
            params.bottomMargin = insets.getSystemWindowInsetBottom();
            params.leftMargin = insets.getSystemWindowInsetLeft();
            params.rightMargin = insets.getSystemWindowInsetRight();
            webView.setLayoutParams(params);
            return insets.consumeSystemWindowInsets();
        });

        // Android edge-swipe navigation for the app's in-page route history.
        webView.setOnTouchListener((view, event) -> {
            float edge = dp(24);
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                backSwipeStartX = event.getX();
                backSwipeStartY = event.getY();
                trackingBackSwipe = backSwipeStartX <= edge
                    || backSwipeStartX >= webView.getWidth() - edge;
            } else if (event.getAction() == MotionEvent.ACTION_UP && trackingBackSwipe) {
                float dx = event.getX() - backSwipeStartX;
                float dy = event.getY() - backSwipeStartY;
                trackingBackSwipe = false;
                boolean fromLeft = backSwipeStartX <= edge && dx >= dp(90);
                boolean fromRight = backSwipeStartX >= webView.getWidth() - edge && dx <= -dp(90);
                if ((fromLeft || fromRight) && Math.abs(dy) < dp(80)) {
                    navigateBackInApp();
                }
            } else if (event.getAction() == MotionEvent.ACTION_CANCEL) {
                trackingBackSwipe = false;
            }
            return false;
        });

        webView.addJavascriptInterface(new AppLockBridge(), "NamhohindDeviceLock");
        webView.addJavascriptInterface(new ExternalLinkBridge(), "NamhohindExternal");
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
            private boolean openExternal(Uri uri) {
                if (uri == null) return false;
                String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
                if ("https".equals(scheme) || "http".equals(scheme)) {
                    String path = uri.getPath() == null ? "" : uri.getPath().toLowerCase();
                    if (path.endsWith(".pdf")) {
                        try {
                            Intent pdfIntent = new Intent(Intent.ACTION_VIEW, uri);
                            startActivity(Intent.createChooser(pdfIntent, "PDF खोलें"));
                        } catch (Exception e) {
                            new android.app.AlertDialog.Builder(MainActivity.this)
                                .setMessage("PDF खोलने के लिए PDF viewer या browser उपलब्ध नहीं है।")
                                .setPositiveButton("OK", null).show();
                        }
                        return true;
                    }
                    String host = uri.getHost();
                    if (isTrustedHost(host)) return false;
                } else if (!("mailto".equals(scheme) || "tel".equals(scheme)
                        || "sms".equals(scheme) || "smsto".equals(scheme)
                        || "whatsapp".equals(scheme))) {
                    return false;
                }
                try {
                    Intent intent;
                    if ("mailto".equals(scheme)) {
                        intent = new Intent(Intent.ACTION_SENDTO, uri);
                    } else {
                        intent = new Intent(Intent.ACTION_VIEW, uri);
                    }
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    return true;
                } catch (android.content.ActivityNotFoundException e) {
                    if ("https".equals(scheme) || "http".equals(scheme)) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, uri));
                            return true;
                        } catch (Exception ignored) { }
                    }
                    new android.app.AlertDialog.Builder(MainActivity.this)
                        .setMessage("No app is available to open this link. Please install or set up the required app.")
                        .setPositiveButton("OK", null).show();
                    return true;
                } catch (Exception e) {
                    return true;
                }
            }

            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (AUTH_SCHEME.equals(uri.getScheme())) {
                    pendingAuthCallback = uri.toString();
                    callbackAttempts = 0;
                    deliverPendingCallback();
                    return true;
                }
                String host = uri.getHost();
                if (host != null && host.equals("qrgbwqujgbkknhhvohvs.supabase.co")
                        && uri.getPath() != null && uri.getPath().startsWith("/auth/v1/authorize")) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (Exception ignored) { }
                    return true;
                }
                return openExternal(uri);
            }

            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                Uri uri = Uri.parse(url);
                if (AUTH_SCHEME.equals(uri.getScheme())) {
                    pendingAuthCallback = uri.toString();
                    callbackAttempts = 0;
                    deliverPendingCallback();
                    return true;
                }
                return openExternal(uri);
            }

            @Override public void onPageFinished(WebView view, String url) {
                view.evaluateJavascript("(function(){if(window.__nhExternalLinksBound)return;window.__nhExternalLinksBound=true;document.addEventListener('click',function(e){var a=e.target&&e.target.closest?e.target.closest('a'):null;if(!a)return;var h=a.href||'';if(/^mailto:/i.test(h)||/^whatsapp:/i.test(h)||/^tel:/i.test(h)||/^sms:/i.test(h)||/^smsto:/i.test(h)||/^https?:\\/\\/(wa\\.me|api\\.whatsapp\\.com|www\\.whatsapp\\.com|whatsapp\\.com)(\\/|$)/i.test(h)){e.preventDefault();e.stopPropagation();if(window.NamhohindExternal)window.NamhohindExternal.openExternal(h);}},true);})()", null);
                deliverPendingCallback();
            }
        });

        setContentView(appRoot);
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

    private void navigateBackInApp() {
        if (webView == null) {
            finish();
            return;
        }
        // The site uses History API routes; WebView.canGoBack() does not see pushState entries.
        webView.evaluateJavascript(
            "(function(){try{if(typeof window.nhHandleNativeBack==='function'&&window.nhHandleNativeBack())return true;if(history.length>1){history.back();return true;}return false;}catch(e){return false;}})()",
            value -> {
                if ("true".equals(value)) return;
                if (webView != null && webView.canGoBack()) webView.goBack();
                else finish();
            }
        );
    }

}
