package fr.manu.paris10k;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

// L'appli affiche la page des paris. À chaque ouverture, elle va chercher la dernière version
// en ligne et se met à jour toute seule. Sans réseau, elle s'ouvre avec la dernière version gardée.
public class MainActivity extends Activity {
    static final String EN_LIGNE = "https://raw.githubusercontent.com/manuelbotelho37-commits/MesMessagesApp/paris-10k/paris-10k/app.html";
    static final String BASE = "https://paris10k.app/";
    WebView web;
    File garde;
    String actuelle;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setBackgroundColor(0xFF0C0C0E);
        setContentView(web);
        garde = new File(getFilesDir(), "app.html");
        try {
            actuelle = garde.exists() ? lire(new FileInputStream(garde)) : lire(getAssets().open("app.html"));
        } catch (Exception e) {
            actuelle = "";
        }
        afficher(actuelle);
        verifier(false);
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        verifier(true);
    }

    void afficher(String h) {
        web.loadDataWithBaseURL(BASE, h, "text/html", "utf-8", null);
    }

    void verifier(final boolean dire) {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(EN_LIGNE + "?t=" + System.currentTimeMillis()).openConnection();
                c.setUseCaches(false);
                c.setConnectTimeout(8000);
                c.setReadTimeout(15000);
                if (c.getResponseCode() != 200) return;
                final String n = lire(c.getInputStream());
                if (!n.contains("id=\"state\"") || n.equals(actuelle)) return;
                try (FileOutputStream o = new FileOutputStream(garde)) {
                    o.write(n.getBytes(StandardCharsets.UTF_8));
                }
                actuelle = n;
                runOnUiThread(() -> {
                    afficher(n);
                    Toast.makeText(this, "Appli mise à jour", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    static String lire(InputStream in) throws Exception {
        try (InputStream i = in) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] t = new byte[16384];
            int r;
            while ((r = i.read(t)) > 0) o.write(t, 0, r);
            return new String(o.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}
