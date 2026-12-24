package local.questtools;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.Toast;

/** Opens Android Developer options (Wireless debugging) on Quest, then closes. */
public class OpenWirelessDebugging extends Activity {
    private static final String SETTINGS = "com.android.settings";
    private static final String DISABLED = "com.android.settings.development.DevelopmentSettingsDisabledActivity";
    private static final int FLAGS = Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!start(highlightIntent()) && !start(tileIntent())) {
            Toast.makeText(this, "Developer options not reachable. Turn on Developer Mode first.", Toast.LENGTH_LONG).show();
        }
        finish();
    }

    // Developer options, scrolled to the Wireless debugging entry.
    private static Intent highlightIntent() {
        Bundle args = new Bundle();
        args.putString(":settings:fragment_args_key", "toggle_adb_wireless");
        return new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS")
                .setPackage(SETTINGS)
                .putExtra(":settings:show_fragment_args", args)
                .addFlags(FLAGS);
    }

    // Long-press action of the Wireless debugging Quick Settings tile.
    private static Intent tileIntent() {
        return new Intent("android.service.quicksettings.action.QS_TILE_PREFERENCES")
                .setPackage(SETTINGS)
                .putExtra(Intent.EXTRA_COMPONENT_NAME,
                        new ComponentName(SETTINGS, SETTINGS + ".development.qstile.DevelopmentTiles$WirelessDebugging"))
                .addFlags(FLAGS);
    }

    // Start only if the intent resolves to the exported Developer options dashboard.
    private boolean start(Intent intent) {
        ResolveInfo ri = getPackageManager().resolveActivity(intent, 0);
        ActivityInfo ai = ri == null ? null : ri.activityInfo;
        if (ai == null || !SETTINGS.equals(ai.packageName) || !ai.exported || DISABLED.equals(ai.name)) return false;
        try {
            startActivity(intent);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
