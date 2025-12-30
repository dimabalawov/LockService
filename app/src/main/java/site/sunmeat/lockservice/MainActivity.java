package site.sunmeat.lockservice;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_ENABLE_ADMIN = 1;
    private DevicePolicyManager devicePolicyManager;
    private ComponentName compName;
    private PowerManager powerManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        devicePolicyManager = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        compName = new ComponentName(this, MyAdminReceiver.class);

        Button btnEnable = findViewById(R.id.btnEnableAdmin);
        Button btnSleep = findViewById(R.id.btnSleepWake);

        btnEnable.setOnClickListener(v -> {
            Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, compName);
            intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Потрібно для вимкнення екрану");
            startActivityForResult(intent, REQUEST_CODE_ENABLE_ADMIN);
        });

        btnSleep.setOnClickListener(v -> {
            boolean active = devicePolicyManager.isAdminActive(compName);
            if (active) {
                performSleepAndWakeCycle();
            } else {
                Toast.makeText(this, "Спочатку натисніть кнопку 1!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performSleepAndWakeCycle() {
        Toast.makeText(this, "На добраніч! Прокинусь через 5 сек...", Toast.LENGTH_SHORT).show();

        devicePolicyManager.lockNow();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            wakeUpScreen();
        }, 5000);
    }

    private void wakeUpScreen() {
        PowerManager.WakeLock wakeLock = powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "MyApp:WakeUpTag"
        );

        wakeLock.acquire(3000);
    }
}