package io.github.mex040708afk.bitabit;

import android.content.Context;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatImageView;

/** Una imagen cuadrada del ancho que le den: las carátulas de la rejilla. */
public final class SquareImageView extends AppCompatImageView {

    public SquareImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, widthMeasureSpec);
        int side = getMeasuredWidth();
        setMeasuredDimension(side, side);
    }
}
