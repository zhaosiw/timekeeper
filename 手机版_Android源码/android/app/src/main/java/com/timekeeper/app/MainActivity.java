package com.timekeeper.app;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import com.getcapacitor.BridgeActivity;
import java.util.ArrayList;

public class MainActivity extends BridgeActivity {
    private static final int PERMISSION_REQUEST_CODE = 1001;
    private static final String CHANNEL_ID = "timekeeper_reminder";
    private String pendingPermissionCallback = null;
    private String speechResultCallback = null;
    private ActivityResultLauncher<Intent> speechLauncher;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getBridge().getWebView().addJavascriptInterface(new AndroidBridge(), "_AndroidBridge");
        createNotificationChannel();
        
        speechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    String text = (matches != null && !matches.isEmpty()) ? matches.get(0) : "";
                    sendSpeechResult(text);
                } else {
                    sendSpeechResult("");
                }
            }
        );
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "补录提醒", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("每日补录提醒通知");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void sendSpeechResult(String text) {
        if (speechResultCallback != null) {
            final String escaped = text.replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n");
            getBridge().getWebView().post(() ->
                getBridge().getWebView().evaluateJavascript(
                    speechResultCallback + "('" + escaped + "')", null));
            speechResultCallback = null;
        }
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void requestPermissions(String callbackId) {
            pendingPermissionCallback = callbackId;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                String[] permissions = {
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                };
                ActivityCompat.requestPermissions(MainActivity.this, permissions, PERMISSION_REQUEST_CODE);
            } else {
                callCallback(true);
            }
        }

        @JavascriptInterface
        public boolean hasPermission(String permission) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return ContextCompat.checkSelfPermission(MainActivity.this, permission)
                        == PackageManager.PERMISSION_GRANTED;
            }
            return true;
        }

        @JavascriptInterface
        public boolean hasRecordAudio() {
            return hasPermission(Manifest.permission.RECORD_AUDIO);
        }

        @JavascriptInterface
        public void startSpeechRecognition(String callbackId) {
            speechResultCallback = callbackId;
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "请说话...");
            try {
                speechLauncher.launch(intent);
            } catch (Exception e) {
                sendSpeechResult("");
            }
        }

        @JavascriptInterface
        public void stopSpeechRecognition() {
            // RecognizerIntent is handled by system UI, stop is not needed
        }

        @JavascriptInterface
        public void showNotification(String title, String message) {
            NotificationCompat.Builder builder = new NotificationCompat.Builder(MainActivity.this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED) {
                    NotificationManagerCompat.from(MainActivity.this).notify((int) System.currentTimeMillis(), builder.build());
                }
            } else {
                NotificationManagerCompat.from(MainActivity.this).notify((int) System.currentTimeMillis(), builder.build());
            }
        }
    }

    private void callCallback(boolean granted) {
        if (pendingPermissionCallback != null) {
            getBridge().getWebView().post(() ->
                getBridge().getWebView().evaluateJavascript(
                    pendingPermissionCallback + "(" + granted + ")", null));
            pendingPermissionCallback = null;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            callCallback(allGranted);
        }
    }
}