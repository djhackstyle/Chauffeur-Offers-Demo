package com.executivetransit.offersdemo;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import java.util.Locale;

public final class PickupSignActivity extends Activity {
    static final String PASSENGER_NAME = "passenger_name";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String passenger = getIntent().getStringExtra(PASSENGER_NAME);
        if (passenger == null || passenger.trim().isEmpty()) {
            finish();
            return;
        }
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        }
        setContentView(new SignView(displayName(passenger)));
        hideSystemBars();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) hideSystemBars();
    }

    private void hideSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.systemBars());
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    static String displayName(String passenger) {
        String name = passenger.trim().replaceAll("\\s+", " ");
        // The sign omits the greeting title shown in Ride Details.
        String withoutTitle = name.replaceFirst("(?i)^(?:mr|mrs|ms|miss|mx|dr|prof)\\.? ", "");
        return (withoutTitle.isEmpty() ? name : withoutTitle).toUpperCase(Locale.ROOT);
    }

    private final class SignView extends View {
        private final Bitmap wordmark;
        private final String passenger;
        private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        private final Rect bounds = new Rect();
        private final RectF logoArea = new RectF();

        SignView(String passenger) {
            super(PickupSignActivity.this);
            this.passenger = passenger;
            wordmark = BitmapFactory.decodeResource(getResources(), R.drawable.pickup_wordmark);
            setBackgroundColor(getColor(R.color.pickup_sign_blue));
            setContentDescription("Pickup sign for " + passenger);
            namePaint.setColor(0xff0e121a);
            namePaint.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width == 0 || height == 0) return;

            canvas.save();
            if (height > width) {
                // Preserve the horizontal sign on devices that ignore the landscape request.
                canvas.translate(width, 0);
                canvas.rotate(90);
                width = getHeight();
                height = getWidth();
            }
            float left = width * 0.091f;
            float logoTop = height * 0.058f;
            float scale = Math.min(width * 0.82f / wordmark.getWidth(),
                height * 0.337f / wordmark.getHeight());
            logoArea.set(left, logoTop, left + wordmark.getWidth() * scale,
                logoTop + wordmark.getHeight() * scale);
            canvas.drawBitmap(wordmark, null, logoArea, bitmapPaint);

            // Fit the visible letter height to the sign, and shrink longer names to fit its width.
            namePaint.setTextSize(height * 0.19f);
            namePaint.getTextBounds(passenger, 0, passenger.length(), bounds);
            float fitHeight = height * 0.143f / Math.max(1, bounds.height());
            float fitWidth = width * 0.818f / Math.max(1, namePaint.measureText(passenger));
            namePaint.setTextSize(namePaint.getTextSize() * Math.min(fitHeight, fitWidth));
            namePaint.getTextBounds(passenger, 0, passenger.length(), bounds);
            canvas.drawText(passenger, left - bounds.left, height * 0.768f - bounds.top, namePaint);
            canvas.restore();
        }
    }
}
