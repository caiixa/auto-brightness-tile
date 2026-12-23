package com.caiixa.abtile;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentSender;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.service.quicksettings.TileService;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("自动亮度快捷块");
        title.setTextSize(22);
        root.addView(title);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, pad, 0, pad);
        root.addView(status);

        Button add = new Button(this);
        add.setText("添加到快捷设置");
        add.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestAddTile(); }
        });
        root.addView(add);

        Button perm = new Button(this);
        perm.setText("授予「修改系统设置」权限");
        perm.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });
        root.addView(perm);

        Button toggle = new Button(this);
        toggle.setText("直接切换自动亮度");
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean cur = AutoBrightnessTileService.isAuto(getContentResolver());
                AutoBrightnessTileService.setAuto(getContentResolver(), !cur);
                refresh();
            }
        });
        root.addView(toggle);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean auto = AutoBrightnessTileService.isAuto(getContentResolver());
        boolean canWrite = Settings.System.canWrite(this);
        status.setText("当前自动亮度：" + (auto ? "开" : "关")
                + "\n修改系统设置权限：" + (canWrite ? "已授予" : "未授予（需先在第 2 个按钮里打开）"));
        status.setTextColor(canWrite ? Color.rgb(60, 160, 60) : Color.rgb(200, 60, 60));
    }

    private void requestAddTile() {
        if (Build.VERSION.SDK_INT >= 33) {
            PendingIntent pi = PendingIntent.getBroadcast(this, 0,
                    new Intent("com.caiixa.abtile.ADD_RESULT"), PendingIntent.FLAG_IMMUTABLE);
            IntentSender sender = pi.getIntentSender();
            android.app.StatusBarManager sbm = getSystemService(android.app.StatusBarManager.class);
            if (sbm == null) return;
            android.graphics.drawable.Icon icon = android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_ab);
            sbm.requestAddTileService(
                    new ComponentName(this, AutoBrightnessTileService.class),
                    "自动亮度", icon, getMainExecutor(), new java.util.function.Consumer<Integer>() {
                        @Override public void accept(Integer code) { }
                    });
        }
    }
}
