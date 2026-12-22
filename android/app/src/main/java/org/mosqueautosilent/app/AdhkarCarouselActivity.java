package org.mosqueautosilent.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;

/** Landscape, immersive presentation of the supplied five image panels. */
public final class AdhkarCarouselActivity extends Activity {
    private static final String[] IMAGES = {
        "adhkar_light_01", "adhkar_light_02", "adhkar_light_03", "adhkar_light_04", "adhkar_light_05"
    };
    private ImageView image;
    private int index;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN |
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        image = new ImageView(this);
        image.setBackgroundColor(Color.BLACK);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        String imageName = IMAGES[index];
        int imageId = getResources().getIdentifier(imageName, "drawable", getPackageName());
        if (imageId != 0) image.setImageResource(imageId);
        image.setContentDescription("Supplication for light, panel 1 of 5");
        GestureDetector gestures = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onFling(MotionEvent start, MotionEvent end, float velocityX, float velocityY) {
                float dx = end.getX() - start.getX();
                float dy = end.getY() - start.getY();
                if (Math.abs(dx) < 70 || Math.abs(dx) < Math.abs(dy) * 1.2f) return false;
                if (dx < 0) {
                    if (index == IMAGES.length - 1) {
                        setResult(Activity.RESULT_OK);
                        finish();
                    } else show(index + 1);
                } else if (index > 0) show(index - 1);
                return true;
            }
        });
        image.setOnTouchListener((view, event) -> gestures.onTouchEvent(event));
        setContentView(image);
    }

    private void show(int next) {
        index = Math.max(0, Math.min(IMAGES.length - 1, next));
        int imageId = getResources().getIdentifier(IMAGES[index], "drawable", getPackageName());
        if (imageId != 0) image.setImageResource(imageId);
        image.setContentDescription("Supplication for light, panel " + (index + 1) + " of " + IMAGES.length);
    }
}
