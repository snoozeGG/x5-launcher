package io.github.x5launcher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * A phone between the two halves of the controller. The halves sit apart when the controller is
 * unplugged and close onto the phone when it is connected.
 */
public class ControllerView extends View {
    // Drawing units. The picture is WIDTH x HEIGHT and is scaled to fit the view.
    private static final float WIDTH = 340, HEIGHT = 130, GAP = 20;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path grip = new Path();
    private final int body = getContext().getColor(R.color.raised);
    private final int edge = getContext().getColor(R.color.outline);
    private final int muted = getContext().getColor(R.color.text_muted);
    private final int accent = getContext().getColor(R.color.accent);
    private final int screen = getContext().getColor(R.color.background);

    private Drawable icon;
    private boolean connected;
    private boolean ready;
    private float closed;
    private ValueAnimator animator;

    public ControllerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        // The left half, with its inner edge at x = 84. The right half is mirrored.
        grip.moveTo(84, 14);
        grip.lineTo(52, 14);
        grip.cubicTo(30, 14, 22, 28, 20, 48);
        grip.lineTo(14, 96);
        grip.cubicTo(12, 116, 34, 122, 46, 108);
        grip.cubicTo(54, 99, 62, 96, 84, 96);
        grip.close();
    }

    void setConnected(boolean now) {
        if (ready && now == connected) return;
        connected = now;
        if (animator != null) animator.cancel();
        float target = now ? 1 : 0;
        if (!ready) {
            ready = true;
            closed = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(closed, target);
        animator.setDuration(350);
        animator.setInterpolator(new DecelerateInterpolator(2));
        animator.addUpdateListener(a -> {
            closed = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    void setScreenIcon(Drawable source) {
        // A copy, because the same icon is shown at another size elsewhere on the screen.
        icon = source == null || source.getConstantState() == null ? source
                : source.getConstantState().newDrawable(getResources()).mutate();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float scale = Math.min(getWidth() / WIDTH, getHeight() / HEIGHT);
        canvas.translate((getWidth() - WIDTH * scale) / 2, (getHeight() - HEIGHT * scale) / 2);
        canvas.scale(scale, scale);

        // Phone
        rect.set(86, 12, 254, 98);
        fill(edge);
        canvas.drawRoundRect(rect, 12, 12, paint);
        rect.inset(3, 3);
        fill(screen);
        canvas.drawRoundRect(rect, 9, 9, paint);
        if (icon != null) {
            icon.setBounds(148, 33, 192, 77);
            icon.setAlpha(110 + Math.round(145 * closed));
            icon.draw(canvas);
        }

        float apart = GAP * (1 - closed) * 0.7f;
        canvas.save();
        canvas.translate(-apart, 0);
        drawGrip(canvas, true);
        canvas.restore();
        canvas.save();
        canvas.translate(WIDTH + apart, 0);
        canvas.scale(-1, 1);
        drawGrip(canvas, false);
        canvas.restore();
    }

    private void drawGrip(Canvas canvas, boolean left) {
        fill(body);
        canvas.drawPath(grip, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f);
        paint.setColor(connected ? accent : edge);
        canvas.drawPath(grip, paint);

        // Stick above and D-pad below on the left; buttons above and stick below on the right.
        drawStick(canvas, left ? 52 : 60, left ? 37 : 76);
        fill(connected ? accent : muted);
        if (left) {
            canvas.drawRoundRect(53, 73, 73, 79, 2, 2, paint);
            canvas.drawRoundRect(60, 66, 66, 86, 2, 2, paint);
        } else {
            canvas.drawCircle(52, 28, 4, paint);
            canvas.drawCircle(52, 46, 4, paint);
            canvas.drawCircle(43, 37, 4, paint);
            canvas.drawCircle(61, 37, 4, paint);
        }
    }

    private void drawStick(Canvas canvas, float x, float y) {
        fill(screen);
        canvas.drawCircle(x, y, 12, paint);
        fill(edge);
        canvas.drawCircle(x, y, 8, paint);
    }

    private void fill(int color) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }
}
