package ao.natulaec.app;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.util.Base64;
import android.webkit.ValueCallback;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** App Natula-ec: abre a parte do sistema (Caixa, Admin ou Stock) num ecrã próprio. */
public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> escolha;
    private static final int PEDIDO_FICHEIRO = 7;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setCacheMode(temInternet() ? WebSettings.LOAD_DEFAULT : WebSettings.LOAD_CACHE_ELSE_NETWORK);
        s.setUserAgentString(s.getUserAgentString() + " NatulaEcApp/" + BuildConfig.VERSION_NAME + " (" + BuildConfig.FLAVOR + ")");

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (escolha != null) escolha.onReceiveValue(null);
                escolha = cb;
                boolean imagem = false, pdf = false;
                for (String t : params.getAcceptTypes()) {
                    if (t == null) continue;
                    if (t.startsWith("image")) imagem = true;
                    if (t.contains("pdf")) pdf = true;
                }
                Intent i = params.createIntent();
                if (params.getMode() == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE) i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                if (imagem && pdf) {
                    i.setType("*/*");
                    i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "application/pdf"});
                } else if (imagem) {
                    i.setType("image/*");
                } else {
                    i.setType("*/*");
                    i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                            "application/vnd.ms-excel", "text/csv", "text/comma-separated-values", "text/plain"});
                }
                try { startActivityForResult(Intent.createChooser(i, imagem ? (pdf ? "Escolher foto ou PDF" : "Escolher foto") : "Escolher planilha"), PEDIDO_FICHEIRO); }
                catch (Exception e) { escolha = null; aviso("Não foi possível abrir os ficheiros."); return false; }
                return true;
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String host = u.getHost() == null ? "" : u.getHost();
                if (host.endsWith("github.io") || host.endsWith("firebaseapp.com")) return false;
                abrirFora(u.toString());
                return true;
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    v.loadData("<html><body style='font-family:sans-serif;padding:32px;text-align:center'>"
                            + "<h2>Sem ligação</h2><p>Verifique a internet e toque para tentar de novo.</p>"
                            + "<button style='font-size:18px;padding:12px 24px' onclick='location.href=\""
                            + BuildConfig.APP_URL + "\"'>Tentar de novo</button></body></html>",
                            "text/html; charset=utf-8", "UTF-8");
                }
            }
        });
        web.addJavascriptInterface(new Ponte(), "NatulaAndroid");

        if (estado != null) web.restoreState(estado);
        else web.loadUrl(BuildConfig.APP_URL);
    }

    private boolean temInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm == null ? null : cm.getActiveNetworkInfo();
        return ni != null && ni.isConnected();
    }

    @Override
    protected void onActivityResult(int pedido, int resultado, Intent dados) {
        super.onActivityResult(pedido, resultado, dados);
        if (pedido == PEDIDO_FICHEIRO && escolha != null) {
            android.net.Uri[] res = null;
            if (resultado == RESULT_OK && dados != null && dados.getClipData() != null) {
                android.content.ClipData cd = dados.getClipData();
                res = new android.net.Uri[cd.getItemCount()];
                for (int k = 0; k < cd.getItemCount(); k++) res[k] = cd.getItemAt(k).getUri();
            } else {
                res = WebChromeClient.FileChooserParams.parseResult(resultado, dados);
            }
            escolha.onReceiveValue(res);
            escolha = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    private void aviso(final String txt) {
        runOnUiThread(() -> Toast.makeText(this, txt, Toast.LENGTH_LONG).show());
    }

    /** Funções que a página pode chamar: guardar ficheiros e imprimir. */
    /** Abre fora da app: WhatsApp, telefone, email, intent:// e páginas externas. */
    private void abrirFora(String url) {
        try {
            Intent i;
            if (url.startsWith("intent:")) {
                i = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                try { startActivity(i); return; } catch (Exception e) {
                    String fb = i.getStringExtra("browser_fallback_url");
                    if (fb != null) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(fb))); return; }
                    throw e;
                }
            }
            Uri u = Uri.parse(url);
            String h = u.getHost() == null ? "" : u.getHost();
            if (h.equals("wa.me") || h.endsWith("whatsapp.com")) {
                String tel = h.equals("wa.me") ? u.getPath().replace("/", "") : u.getQueryParameter("phone");
                String txt = u.getQueryParameter("text");
                Uri w = Uri.parse("whatsapp://send?phone=" + (tel == null ? "" : tel) + (txt == null ? "" : "&text=" + Uri.encode(txt)));
                try { startActivity(new Intent(Intent.ACTION_VIEW, w)); return; } catch (Exception ignored) { }
            }
            startActivity(new Intent(Intent.ACTION_VIEW, u));
        } catch (Exception e) {
            aviso("Não foi possível abrir: instale o WhatsApp ou tente de novo.");
        }
    }

    private class Ponte {
        @JavascriptInterface
        public void abrir(final String url) {
            runOnUiThread(() -> abrirFora(url));
        }

        @JavascriptInterface
        public void saveFile(String nome, String tipo, String conteudo) {
            gravar(nome, tipo, conteudo.getBytes(StandardCharsets.UTF_8));
        }

        @JavascriptInterface
        public void saveBase64(String nome, String tipo, String b64) {
            gravar(nome, tipo, Base64.decode(b64, Base64.DEFAULT));
        }

        private void gravar(String nome, String tipo, byte[] dados) {
            try {
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.Downloads.DISPLAY_NAME, nome);
                    v.put(MediaStore.Downloads.MIME_TYPE, tipo);
                    v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    if (uri == null) throw new Exception("sem acesso às Transferências");
                    try (OutputStream os = getContentResolver().openOutputStream(uri)) { os.write(dados); }
                    aviso("Guardado em Transferências: " + nome);
                } else {
                    File pasta = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    File f = new File(pasta, nome);
                    try (FileOutputStream os = new FileOutputStream(f)) { os.write(dados); }
                    aviso("Guardado em: " + f.getAbsolutePath());
                }
            } catch (Exception e) {
                aviso("Não foi possível guardar: " + e.getMessage());
            }
        }

        @JavascriptInterface
        public void print() {
            runOnUiThread(() -> {
                PrintManager pm = (PrintManager) getSystemService(PRINT_SERVICE);
                if (pm != null) pm.print("Natula-ec", web.createPrintDocumentAdapter("Natula-ec"),
                        new PrintAttributes.Builder().build());
            });
        }
    }
}
