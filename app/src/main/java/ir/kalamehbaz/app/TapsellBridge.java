package ir.kalamehbaz.app;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONObject;

import ir.tapsell.mediation.Tapsell;
import ir.tapsell.mediation.ad.AdStateListener;
import ir.tapsell.mediation.ad.request.RequestResultListener;
import ir.tapsell.mediation.ad.show.AdShowCompletionState;

/**
 * Bridge between the game's JavaScript and the Tapsell rewarded ad.
 *
 *   JS  ->  AndroidAds.preload()            (optional, warms up an ad)
 *   JS  ->  AndroidAds.show(token)          (user tapped "increase credit")
 *   Java -> window.__adResult({token, rewarded, failed, msg})   (exactly once per show)
 *
 * The reward is granted ONLY when Tapsell reports onRewarded (or COMPLETED).
 */
public class TapsellBridge {
    private static final String ZONE = BuildConfig.TAPSELL_REWARDED_ZONE;
    private static final long LOAD_TIMEOUT_MS = 15000;

    private final Activity activity;
    private final WebView webView;
    private final Handler main = new Handler(Looper.getMainLooper());

    // All fields below are touched on the main thread only.
    private String readyAdId;      // a loaded, not-yet-shown ad
    private boolean loading;       // a request is in flight
    private boolean busy;          // a show() request from JS is being served
    private String token;          // identifies the current show() request
    private Runnable timeout;
    private boolean destroyed;

    TapsellBridge(Activity activity, WebView webView) {
        this.activity = activity;
        this.webView = webView;
    }

    void destroy() {
        destroyed = true;
        main.removeCallbacksAndMessages(null);
    }

    // ---------------- called from JS (background thread) ----------------

    @JavascriptInterface
    public void preload() {
        main.post(() -> { if (readyAdId == null) load(false); });
    }

    @JavascriptInterface
    public void show(final String requestToken) {
        main.post(() -> {
            if (busy) { return; }            // ignore double taps
            busy = true;
            token = requestToken;
            if (readyAdId != null) { play(); return; }
            timeout = () -> finish(false, true, "timeout");
            main.postDelayed(timeout, LOAD_TIMEOUT_MS);
            load(true);
        });
    }

    // ---------------- ad lifecycle (main thread) ----------------

    private void load(final boolean thenPlay) {
        if (loading) return;
        loading = true;
        try {
            Tapsell.requestRewardedAd(ZONE, activity, new RequestResultListener() {
                @Override public void onSuccess(String adId) {
                    loading = false;
                    readyAdId = adId;
                    if (thenPlay && busy) play();
                }
                @Override public void onFailure(String message) {
                    loading = false;
                    if (busy) finish(false, true, "no ad: " + message);
                }
            });
        } catch (Throwable t) {
            loading = false;
            if (busy) finish(false, true, "request: " + t);
        }
    }

    private void play() {
        if (timeout != null) { main.removeCallbacks(timeout); timeout = null; }
        final String adId = readyAdId;
        readyAdId = null;                    // an ad id is single-use
        if (adId == null || activity.isFinishing()) { finish(false, true, "not ready"); return; }
        try {
            Tapsell.showRewardedAd(adId, activity, new AdStateListener.Rewarded() {
                private boolean rewarded;
                @Override public void onAdImpression() { }
                @Override public void onAdClicked() { }
                @Override public void onRewarded() { rewarded = true; }
                @Override public void onAdClosed(AdShowCompletionState state) {
                    boolean ok = rewarded || state == AdShowCompletionState.COMPLETED;
                    finish(ok, false, String.valueOf(state));
                    load(false);             // warm up the next ad
                }
                @Override public void onAdFailed(String message) {
                    finish(false, true, message);
                    load(false);
                }
            });
        } catch (Throwable t) {
            finish(false, true, "show: " + t);
        }
    }

    /** Report the result to JS exactly once per show() request. */
    private void finish(boolean rewarded, boolean failed, String msg) {
        if (!busy) return;
        busy = false;
        if (timeout != null) { main.removeCallbacks(timeout); timeout = null; }
        if (destroyed) return;
        try {
            JSONObject o = new JSONObject();
            o.put("token", token);
            o.put("rewarded", rewarded);
            o.put("failed", failed);
            o.put("msg", msg == null ? "" : msg);
            webView.evaluateJavascript("window.__adResult&&window.__adResult(" + o + ")", null);
        } catch (Exception ignored) { }
    }
}
