package tn.fsb.budget.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Vue personnalisée : camembert dessiné avec un Canvas.
 * Règle du cours : aucun « new » dans onDraw, tout est créé à l'avance.
 */
public class PieChartView extends View {

    public static final int[] COLORS = {
            Color.rgb(46, 125, 107), Color.rgb(242, 165, 65), Color.rgb(198, 40, 40),
            Color.rgb(63, 81, 181), Color.rgb(156, 39, 176), Color.rgb(0, 150, 199),
            Color.rgb(121, 85, 72), Color.rgb(96, 125, 139)
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private double[] values = new double[0];
    private double total = 0;

    public PieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setStyle(Paint.Style.FILL);
    }

    public static int colorAt(int index) {
        return COLORS[index % COLORS.length];
    }

    public void setValues(double[] values) {
        this.values = values;
        total = 0;
        for (double v : values) {
            total += v;
        }
        invalidate();   // demande le redessin
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float size = Math.min(w, h) - 2 * getPaddingLeft() - 16;
        float left = (w - size) / 2f;
        float top = (h - size) / 2f;
        oval.set(left, top, left + size, top + size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (total <= 0) {
            return;
        }
        float start = -90f;   // on démarre en haut
        for (int i = 0; i < values.length; i++) {
            float sweep = (float) (360.0 * values[i] / total);
            paint.setColor(colorAt(i));
            canvas.drawArc(oval, start, sweep, true, paint);
            start += sweep;
        }
    }
}
