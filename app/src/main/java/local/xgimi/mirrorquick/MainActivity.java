package local.xgimi.mirrorquick;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/**
 * Sends the XGIMI-specific {@code com.xgimi.NEWMIRACAST} intent so the projector's
 * built-in Miracast receiver page (WifiDisplayActivity) comes to the foreground.
 * Falls back to the explicit activity component on firmware builds that do not
 * register the intent filter.
 */
public class MainActivity extends Activity {
    private static final String ACTION_NEW_MIRACAST = "com.xgimi.NEWMIRACAST";
    private static final String CAST_PACKAGE = "com.xgimi.wirelessscreen";
    private static final String CAST_ACTIVITY = "com.xgimi.wfd.WifiDisplayActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (launchCastPage()) {
            finish();
        }
    }

    private boolean launchCastPage() {
        try {
            Intent intent = new Intent(ACTION_NEW_MIRACAST);
            intent.addCategory(Intent.CATEGORY_DEFAULT);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            return true;
        } catch (Exception ignored) {
            // fall through to the explicit component
        }
        try {
            Intent fallback = new Intent();
            fallback.setClassName(CAST_PACKAGE, CAST_ACTIVITY);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(fallback);
            return true;
        } catch (Exception e) {
            Toast.makeText(this, "未找到投屏页面: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
