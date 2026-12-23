package com.caiixa.abtile;

import android.content.ContentResolver;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * 自动亮度快捷块：每次展开面板 / 点击后都重新从系统设置读取真实状态，
 * 所以图标状态总是与实际一致。
 */
public class AutoBrightnessTileService extends TileService {

    static boolean isAuto(ContentResolver cr) {
        return Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC;
    }

    static boolean setAuto(ContentResolver cr, boolean auto) {
        return Settings.System.putInt(cr, Settings.System.SCREEN_BRIGHTNESS_MODE,
                auto ? Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                     : Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
    }

    @Override
    public void onStartListening() {
        refresh();
    }

    @Override
    public void onClick() {
        boolean cur = isAuto(getContentResolver());
        setAuto(getContentResolver(), !cur);
        refresh();
    }

    private void refresh() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean auto = isAuto(getContentResolver());
        tile.setState(auto ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel("自动亮度");
        tile.updateTile();
    }
}
