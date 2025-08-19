package com.example.appmotosport;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ScaleGestureDetector;
import android.widget.OverScroller;
import androidx.appcompat.widget.AppCompatImageView;

public class ZoomImageView extends AppCompatImageView {

    private ScaleGestureDetector scaleGestureDetector;
    private float scaleFactor = 1.0f;
    private float minScale = 1.0f;
    private float maxScale = 5.0f;

    public ZoomImageView(Context context) {
        super(context);
        init();
    }

    public ZoomImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ZoomImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Iniciar detector de gestos
        scaleGestureDetector = new ScaleGestureDetector(getContext(), new ScaleListener());
        setScaleType(ScaleType.CENTER_INSIDE); // ✅ Muestra la imagen completa y centrada
    }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        scaleGestureDetector.onTouchEvent(event);
        return true;
    }

    @Override
    protected void onDraw(android.graphics.Canvas canvas) {
        canvas.save();
        // Aplica el zoom desde el centro
        canvas.scale(scaleFactor, scaleFactor, getWidth() / 2f, getHeight() / 2f);
        super.onDraw(canvas);
        canvas.restore();
    }

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {
            scaleFactor *= detector.getScaleFactor();

            // Limitar el zoom entre 1.0 (normal) y 5.0 (máximo)
            scaleFactor = Math.max(minScale, Math.min(scaleFactor, maxScale));

            // Refresca la vista
            invalidate();
            return true;
        }
    }

    // Método para resetear el zoom (opcional)
    public void resetZoom() {
        scaleFactor = 1.0f;
        invalidate();
    }
}