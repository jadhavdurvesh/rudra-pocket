package app.rudra.pocket

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import org.json.JSONArray
import org.json.JSONObject

/**
 * RUDRA Pocket: the whole interface is the web page in assets/index.html (the same file the laptop serves),
 * so it looks and behaves the same everywhere. This class only adds what a web page cannot do by itself:
 * scan the pairing QR code, vibrate, post a notification and keep the screen on while you watch.
 * The app can only look and press stop; the laptop enforces that, not this app.
 */
class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private var notifId = 100

    private val scan = registerForActivityResult(ScanContract()) { result ->
        val text = result.contents ?: return@registerForActivityResult
        web.evaluateJavascript("window.onQr && window.onQr(" + JSONObject.quote(text) + ")", null)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW      // the page is local, the laptop is plain http on the LAN
            cacheMode = WebSettings.LOAD_NO_CACHE
        }
        web.setBackgroundColor(0xFF000000.toInt())
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(Bridge(), "RudraNative")
        createChannel()
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        web.loadUrl("file:///android_asset/index.html")
    }

    override fun onBackPressed() {
        // Back from the live screen goes to the connection list first
        web.evaluateJavascript("(function(){var l=document.getElementById('vl');if(l&&l.classList.contains('on')){document.getElementById('bconn').click();return 1}return 0})()") { r ->
            if (r != "1") super.onBackPressed()
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel("rudra_alerts", "Robot alerts", NotificationManager.IMPORTANCE_HIGH)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    inner class Bridge {
        @JavascriptInterface
        fun vibrate(patternJson: String) {
            try {
                val a = JSONArray(patternJson)
                val p = LongArray(a.length()) { a.getLong(it) }
                val v = getSystemService(Vibrator::class.java)
                if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createWaveform(longArrayOf(0) + p, -1))
                else @Suppress("DEPRECATION") v.vibrate(longArrayOf(0) + p, -1)
            } catch (e: Exception) { }
        }

        @JavascriptInterface
        fun pushAlert(title: String, text: String) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return
            val n = NotificationCompat.Builder(this@MainActivity, "rudra_alerts")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title).setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).build()
            NotificationManagerCompat.from(this@MainActivity).notify(notifId++ % 5 + 100, n)
        }

        @JavascriptInterface
        fun keepAwake(on: Boolean) {
            runOnUiThread {
                if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }

        @JavascriptInterface
        fun scanQr() {
            runOnUiThread {
                scan.launch(ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    .setPrompt("Scan the code on the RUDRA tab of your laptop").setBeepEnabled(false).setOrientationLocked(false))
            }
        }
    }
}
