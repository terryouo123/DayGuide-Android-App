package com.weatherappproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MapFragment extends Fragment {

    private WebView webView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 使用你的 fragment_map 布局
        View view = inflater.inflate(R.layout.fragment_map, container, false);
        webView = view.findViewById(R.id.webView);

        setupWebView();
        return view;
    }

    /**
     * 配置 WebView
     */
    private void setupWebView() {
        if (webView == null) return;

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);    // 允许 JS
        webSettings.setDomStorageEnabled(true);     // 允许本地存储
        webSettings.setDatabaseEnabled(true);

        // 缩放支持（地图通常需要手动缩放）
        webSettings.setSupportZoom(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);

        // 确保点击链接不跳出 App
        webView.setWebViewClient(new WebViewClient());

        // 加载地图页面：
        // 如果是本地 HTML: webView.loadUrl("file:///android_asset/map.html");
        // 如果是远程网址: webView.loadUrl("https://your-map-service.com");
        webView.loadUrl("file:///android_asset/map.html");
    }

    /**
     * 处理返回键：由 Activity 调用
     */
    public boolean onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return false;
    }

    @Override
    public void onDestroyView() {
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.clearHistory();
            webView.destroy();
            webView = null;
        }
        super.onDestroyView();
    }
}