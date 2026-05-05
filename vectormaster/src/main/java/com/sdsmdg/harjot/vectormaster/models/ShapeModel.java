package com.sdsmdg.harjot.vectormaster.models;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;

public class ShapeModel {

  public enum ShapeType {
    RECTANGLE,
    OVAL,
    LINE,
    RING
  }

  private String name;
  private ShapeType shapeType = ShapeType.RECTANGLE;
  private float left, top, right, bottom;
  private float width, height;
  private int fillColor = Color.TRANSPARENT;
  private int strokeColor = Color.TRANSPARENT;
  private float strokeWidth;
  private float fillAlpha = 1.0f;
  private float strokeAlpha = 1.0f;
  private float cornerRadius;
  private float topLeftRadius, topRightRadius, bottomLeftRadius, bottomRightRadius;
  private int tintColor = Color.TRANSPARENT;
  private Paint paint;
  private Path path;

  public ShapeModel() {
    paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    path = new Path();
  }

  public void buildPath() {
    path.reset();

    float l = left;
    float t = top;
    float r = right > 0 ? right : width;
    float b = bottom > 0 ? bottom : height;

    RectF rect = new RectF(l, t, r, b);

    switch (shapeType) {
      case RECTANGLE:
        if (hasRoundedCorners()) {
          float[] radii = {
            topLeftRadius > 0 ? topLeftRadius : cornerRadius,
            topLeftRadius > 0 ? topLeftRadius : cornerRadius,
            topRightRadius > 0 ? topRightRadius : cornerRadius,
            topRightRadius > 0 ? topRightRadius : cornerRadius,
            bottomRightRadius > 0 ? bottomRightRadius : cornerRadius,
            bottomRightRadius > 0 ? bottomRightRadius : cornerRadius,
            bottomLeftRadius > 0 ? bottomLeftRadius : cornerRadius,
            bottomLeftRadius > 0 ? bottomLeftRadius : cornerRadius
          };
          path.addRoundRect(rect, radii, Path.Direction.CW);
        } else {
          path.addRect(rect, Path.Direction.CW);
        }
        break;

      case OVAL:
        path.addOval(rect, Path.Direction.CW);
        break;

      case LINE:
        path.moveTo(l, t);
        path.lineTo(r, b);
        break;

      case RING:
        float cx = (l + r) / 2;
        float cy = (t + b) / 2;
        float outerRadius = Math.min(r - l, b - t) / 2;
        float innerRadius = outerRadius * 0.7f;
        path.addCircle(cx, cy, outerRadius, Path.Direction.CW);
        path.addCircle(cx, cy, innerRadius, Path.Direction.CCW);
        break;
    }

    updatePaint();
  }

  private boolean hasRoundedCorners() {
    return cornerRadius > 0
        || topLeftRadius > 0
        || topRightRadius > 0
        || bottomLeftRadius > 0
        || bottomRightRadius > 0;
  }

  private void updatePaint() {
    paint.reset();
    paint.setAntiAlias(true);

    if (fillColor != Color.TRANSPARENT && strokeColor != Color.TRANSPARENT) {
      paint.setStyle(Paint.Style.FILL_AND_STROKE);
      paint.setColor(fillColor);
      paint.setAlpha((int) (255 * fillAlpha));
      paint.setStrokeWidth(strokeWidth);
    } else if (fillColor != Color.TRANSPARENT) {
      paint.setStyle(Paint.Style.FILL);
      paint.setColor(fillColor);
      paint.setAlpha((int) (255 * fillAlpha));
    } else if (strokeColor != Color.TRANSPARENT) {
      paint.setStyle(Paint.Style.STROKE);
      paint.setColor(strokeColor);
      paint.setAlpha((int) (255 * strokeAlpha));
      paint.setStrokeWidth(strokeWidth);
    }

    if (tintColor != Color.TRANSPARENT) {
      paint.setColorFilter(new PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN));
    }
  }

  public void draw(Canvas canvas) {
    if (path != null && !path.isEmpty()) {
      canvas.drawPath(path, paint);
    }
  }

  public void transform(Matrix matrix) {
    if (path != null) {
      path.transform(matrix);
    }
  }

  public Path getScaledAndOffsetPath(float offsetX, float offsetY, float scaleX, float scaleY) {
    Path newPath = new Path(path);
    newPath.offset(offsetX, offsetY);
    Matrix m = new Matrix();
    RectF bounds = new RectF();
    
    newPath.computeBounds(bounds, true);
    m.setScale(scaleX, scaleY, bounds.left, bounds.top);
    newPath.transform(m);
    return newPath;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public ShapeType getShapeType() {
    return shapeType;
  }

  public void setShapeType(ShapeType shapeType) {
    this.shapeType = shapeType;
  }

  public float getLeft() {
    return left;
  }

  public void setLeft(float left) {
    this.left = left;
  }

  public float getTop() {
    return top;
  }

  public void setTop(float top) {
    this.top = top;
  }

  public float getRight() {
    return right;
  }

  public void setRight(float right) {
    this.right = right;
  }

  public float getBottom() {
    return bottom;
  }

  public void setBottom(float bottom) {
    this.bottom = bottom;
  }

  public float getWidth() {
    return width;
  }

  public void setWidth(float width) {
    this.width = width;
    if (right == 0) right = width;
  }

  public float getHeight() {
    return height;
  }

  public void setHeight(float height) {
    this.height = height;
    if (bottom == 0) bottom = height;
  }

  public int getFillColor() {
    return fillColor;
  }

  public void setFillColor(int fillColor) {
    this.fillColor = fillColor;
  }

  public int getStrokeColor() {
    return strokeColor;
  }

  public void setStrokeColor(int strokeColor) {
    this.strokeColor = strokeColor;
  }

  public float getStrokeWidth() {
    return strokeWidth;
  }

  public void setStrokeWidth(float strokeWidth) {
    this.strokeWidth = strokeWidth;
  }

  public float getCornerRadius() {
    return cornerRadius;
  }

  public void setCornerRadius(float cornerRadius) {
    this.cornerRadius = cornerRadius;
  }

  public float getTopLeftRadius() {
    return topLeftRadius;
  }

  public void setTopLeftRadius(float topLeftRadius) {
    this.topLeftRadius = topLeftRadius;
  }

  public float getTopRightRadius() {
    return topRightRadius;
  }

  public void setTopRightRadius(float topRightRadius) {
    this.topRightRadius = topRightRadius;
  }

  public float getBottomLeftRadius() {
    return bottomLeftRadius;
  }

  public void setBottomLeftRadius(float bottomLeftRadius) {
    this.bottomLeftRadius = bottomLeftRadius;
  }

  public float getBottomRightRadius() {
    return bottomRightRadius;
  }

  public void setBottomRightRadius(float bottomRightRadius) {
    this.bottomRightRadius = bottomRightRadius;
  }

  public int getTintColor() {
    return tintColor;
  }

  public void setTintColor(int tintColor) {
    this.tintColor = tintColor;
  }

  public Paint getPaint() {
    return paint;
  }

  public Path getPath() {
    return path;
  }

  public float getFillAlpha() {
    return fillAlpha;
  }

  public void setFillAlpha(float fillAlpha) {
    this.fillAlpha = fillAlpha;
  }

  public float getStrokeAlpha() {
    return strokeAlpha;
  }

  public void setStrokeAlpha(float strokeAlpha) {
    this.strokeAlpha = strokeAlpha;
  }
}
