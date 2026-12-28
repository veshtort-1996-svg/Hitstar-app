package com.example.hitstar

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class YouTubeWebPlayer(context: Context) {
    val webView: WebView = WebView(context).apply {
        settings.apply {
            @SuppressLint("SetJavaScriptEnabled")
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
        }
        webChromeClient = WebChromeClient()
        webViewClient = WebViewClient()
        loadHtmlPlayer()
    }

    private fun WebView.loadHtmlPlayer() {
        val html = """
            <!DOCTYPE html>
            <html>
            <body style="margin:0;background:#000;">
              <div id="player"></div>
              <script src="https://www.youtube.com/iframe_api"></script>
              <script>
                var player;
                var pending = null;
                function onYouTubeIframeAPIReady() {
                  player = new YT.Player('player', {
                    height: '200',
                    width: '200',
                    playerVars: { 'playsinline': 1, 'controls': 0, 'rel': 0 },
                    events: {
                      'onReady': function() {
                        if (pending) {
                          playTrack(pending.id, pending.start);
                          pending = null;
                        }
                      }
                    }
                  });
                }
                function playTrack(videoId, startSec) {
                  if (!player || !player.loadVideoById) {
                    pending = { id: videoId, start: startSec };
                    return;
                  }
                  player.loadVideoById({ videoId: videoId, startSeconds: startSec });
                  player.playVideo();
                }
                function stopTrack() {
                  if (player && player.stopVideo) {
                    player.stopVideo();
                  }
                }
              </script>
            </body>
            </html>
        """.trimIndent()
        loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
    }

    fun play(videoId: String, startSec: Int) {
        if (videoId.isBlank()) return
        webView.evaluateJavascript("playTrack('$videoId', $startSec);", null)
    }

    fun stop() {
        webView.evaluateJavascript("stopTrack();", null)
    }

    fun destroy() {
        stop()
        webView.destroy()
    }
}
