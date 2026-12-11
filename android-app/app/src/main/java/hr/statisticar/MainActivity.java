package hr.statisticar;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Ljuska oko web aplikacije s GitHub Pagesa: podaci idu izravno u Google Sheet preko Apps Script API-ja. */
public class MainActivity extends Activity {
    private static final String URL = "https://ivepredovan.github.io/financijski-statisticar/";
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " StatisticarApp");
        web.setWebChromeClient(new WebChromeClient()); // potrebno za potvrde brisanja (confirm)
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if (u.toString().startsWith(URL)) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, u));
                return true;
            }
        });
        setContentView(web);
        String link = connectUrl(getIntent());
        if (link != null) web.loadUrl(link);
        else if (state != null) web.restoreState(state);
        else web.loadUrl(URL);
    }

    /** statisticar://spoji?k=KOD&i=IME (poveznica za spajanje) -> adresa aplikacije s #spoji=... */
    private static String connectUrl(Intent intent) {
        Uri d = intent == null ? null : intent.getData();
        if (d == null || !"statisticar".equals(d.getScheme())) return null;
        String k = d.getQueryParameter("k"), i = d.getQueryParameter("i");
        if (k == null || i == null) return null;
        return URL + "#spoji=" + Uri.encode(k) + "&ime=" + Uri.encode(i);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String link = connectUrl(intent);
        if (link != null) web.loadUrl(link);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        // tipka natrag prvo zatvara otvoreni obrazac, tek onda aplikaciju
        web.evaluateJavascript(
            "(function(){var p=document.getElementById('page');if(p&&p.classList.contains('open')){closePage();return 1}return 0})()",
            v -> { if (!"1".equals(v)) finish(); });
    }
}
