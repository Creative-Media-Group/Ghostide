package com.sdsmdg.harjot.vectormaster;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;

import com.sdsmdg.harjot.vectormaster.models.ClipPathModel;
import com.sdsmdg.harjot.vectormaster.models.GroupModel;
import com.sdsmdg.harjot.vectormaster.models.PathModel;
import com.sdsmdg.harjot.vectormaster.models.ShapeModel;
import com.sdsmdg.harjot.vectormaster.models.VectorModel;
import com.sdsmdg.harjot.vectormaster.utilities.Utils;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Stack;

public class VectorMasterDrawable extends Drawable {

  private String TAG = "VECTOR_MASTER";
  private VectorModel vectorModel;
  private ShapeModel shapeModel;
  private boolean isShape = false;
  private Context context;
  private Resources resources;
  private int resID = -1;
  private boolean isVector = false;
  private boolean useLegacyParser = true;
  private boolean useLightTheme = true;
  private float offsetX = 0.0f, offsetY = 0.0f;
  private float scaleX = 1.0f, scaleY = 1.0f;
  private Matrix scaleMatrix;
  private int width = -1, height = -1;
  private float scaleRatio, strokeRatio;
  private int left = 0, top = 0;

  private InputStream vectorStream;
  private File vectorFile;

  public VectorMasterDrawable(Context context) {
    this.context = context;
    init();
  }

  public VectorMasterDrawable(Context context, int resID) {
    this.context = context;
    this.resID = resID;
    init();
  }

  public VectorMasterDrawable(Context context, File file) {
    this.context = context;
    this.vectorFile = file;
    init();
  }

  public VectorMasterDrawable(Context context, File file, boolean useLightTheme) {
    this.context = context;
    this.vectorFile = file;
    this.useLightTheme = useLightTheme;
    init();
  }

  public VectorMasterDrawable(Context context, int resID, float offsetX, float offsetY) {
    this.context = context;
    this.resID = resID;
    this.offsetX = offsetX;
    this.offsetY = offsetY;
    init();
  }

  public VectorMasterDrawable(
      Context context, int resID, float offsetX, float offsetY, float scaleX, float scaleY) {
    this.context = context;
    this.resID = resID;
    this.offsetX = offsetX;
    this.offsetY = offsetY;
    this.scaleX = scaleX;
    this.scaleY = scaleY;
    init();
  }

  private void init() {
    try {
      resources = context.getResources();

      if (vectorFile != null) {
        vectorStream = new FileInputStream(vectorFile);
      }

      XmlPullParser xpp;
      if (vectorStream != null) {
        XmlPullParserFactory parserFactory = XmlPullParserFactory.newInstance();
        parserFactory.setNamespaceAware(true);
        xpp = parserFactory.newPullParser();
        xpp.setInput(vectorStream, "utf-8");
      } else if (resID != -1) {
        xpp = resources.getXml(resID);
      } else {
        return;
      }

      int event = xpp.getEventType();
      while (event != XmlPullParser.END_DOCUMENT) {
        if (event == XmlPullParser.START_TAG) {
          String name = xpp.getName();
          if ("vector".equals(name)) {
            isVector = true;
            isShape = false;
            buildVectorModel(xpp);
            return;
          } else if ("shape".equals(name)) {
            isVector = false;
            isShape = true;
            buildShape(xpp);
            return;
          }
        }
        event = xpp.next();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void buildShape(XmlPullParser parser) {
    shapeModel = new ShapeModel();

    try {
      int event = parser.getEventType();

      while (event != XmlPullParser.END_DOCUMENT) {
        String name = parser.getName();

        if (event == XmlPullParser.START_TAG) {
          switch (name) {
            case "solid":
              String color = parser.getAttributeValue(null, "color");
              if (color != null) {
                shapeModel.setFillColor(Color.parseColor(color));
              }
              break;
            case "stroke":
              String strokeColor = parser.getAttributeValue(null, "color");
              String strokeWidth = parser.getAttributeValue(null, "width");
              if (strokeColor != null) {
                shapeModel.setStrokeColor(Color.parseColor(strokeColor));
              }
              if (strokeWidth != null) {
                shapeModel.setStrokeWidth(
                    Float.parseFloat(strokeWidth.replace("dp", "").replace("dip", "")));
              }
              break;
            case "corners":
              String radius = parser.getAttributeValue(null, "radius");
              String topLeftRadius = parser.getAttributeValue(null, "topLeftRadius");
              String topRightRadius = parser.getAttributeValue(null, "topRightRadius");
              String bottomLeftRadius = parser.getAttributeValue(null, "bottomLeftRadius");
              String bottomRightRadius = parser.getAttributeValue(null, "bottomRightRadius");
              if (radius != null) {
                shapeModel.setCornerRadius(
                    Float.parseFloat(radius.replace("dp", "").replace("dip", "")));
              }
              if (topLeftRadius != null) {
                shapeModel.setTopLeftRadius(
                    Float.parseFloat(topLeftRadius.replace("dp", "").replace("dip", "")));
              }
              if (topRightRadius != null) {
                shapeModel.setTopRightRadius(
                    Float.parseFloat(topRightRadius.replace("dp", "").replace("dip", "")));
              }
              if (bottomLeftRadius != null) {
                shapeModel.setBottomLeftRadius(
                    Float.parseFloat(bottomLeftRadius.replace("dp", "").replace("dip", "")));
              }
              if (bottomRightRadius != null) {
                shapeModel.setBottomRightRadius(
                    Float.parseFloat(bottomRightRadius.replace("dp", "").replace("dip", "")));
              }
              break;
            case "size":
              String w = parser.getAttributeValue(null, "width");
              if (w != null) {
                shapeModel.setWidth(Float.parseFloat(w.replace("dp", "").replace("dip", "")));
              }
              String h = parser.getAttributeValue(null, "height");
              if (h != null) {
                shapeModel.setHeight(Float.parseFloat(h.replace("dp", "").replace("dip", "")));
              }
              break;
            case "padding":
              break;
          }
        } else if (event == XmlPullParser.END_TAG && "shape".equals(name)) {
          shapeModel.buildPath();
          break;
        }

        event = parser.next();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void buildVectorModel(XmlPullParser xpp) {
    int tempPosition;
    PathModel pathModel = new PathModel();
    vectorModel = new VectorModel();
    GroupModel groupModel = new GroupModel();
    ClipPathModel clipPathModel = new ClipPathModel();
    ShapeModel shapeModelLocal = new ShapeModel();
    Stack<GroupModel> groupModelStack = new Stack<>();

    try {
      tempPosition = getAttrPosition(xpp, "viewportWidth");
      vectorModel.setViewportWidth(
          (tempPosition != -1)
              ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
              : DefaultValues.VECTOR_VIEWPORT_WIDTH);

      tempPosition = getAttrPosition(xpp, "viewportHeight");
      vectorModel.setViewportHeight(
          (tempPosition != -1)
              ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
              : DefaultValues.VECTOR_VIEWPORT_HEIGHT);

      tempPosition = getAttrPosition(xpp, "alpha");
      vectorModel.setAlpha(
          (tempPosition != -1)
              ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
              : DefaultValues.VECTOR_ALPHA);

      tempPosition = getAttrPosition(xpp, "name");
      vectorModel.setName((tempPosition != -1) ? xpp.getAttributeValue(tempPosition) : null);

      tempPosition = getAttrPosition(xpp, "width");
      vectorModel.setWidth(
          (tempPosition != -1)
              ? Utils.getFloatFromDimensionString(xpp.getAttributeValue(tempPosition))
              : DefaultValues.VECTOR_WIDTH);

      tempPosition = getAttrPosition(xpp, "height");
      vectorModel.setHeight(
          (tempPosition != -1)
              ? Utils.getFloatFromDimensionString(xpp.getAttributeValue(tempPosition))
              : DefaultValues.VECTOR_HEIGHT);

      int event = xpp.next();
      while (event != XmlPullParser.END_DOCUMENT) {
        String name = xpp.getName();
        switch (event) {
          case XmlPullParser.START_TAG:
            switch (name) {
              case "path":
                pathModel = new PathModel();

                tempPosition = getAttrPosition(xpp, "name");
                pathModel.setName(
                    (tempPosition != -1) ? xpp.getAttributeValue(tempPosition) : null);

                tempPosition = getAttrPosition(xpp, "fillAlpha");
                pathModel.setFillAlpha(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_FILL_ALPHA);

                tempPosition = getAttrPosition(xpp, "fillColor");
                pathModel.setFillColor(
                    (tempPosition != -1)
                        ? Utils.getColorFromStringTheme(
                            xpp.getAttributeValue(tempPosition), useLightTheme)
                        : DefaultValues.PATH_FILL_COLOR);

                tempPosition = getAttrPosition(xpp, "fillType");
                pathModel.setFillType(
                    (tempPosition != -1)
                        ? Utils.getFillTypeFromString(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_FILL_TYPE);

                tempPosition = getAttrPosition(xpp, "pathData");
                if (xpp.getAttributeValue(tempPosition).startsWith("@string/")) {
                  pathModel.setPathData("0");
                  isVector = false;
                } else {
                  pathModel.setPathData(
                      (tempPosition != -1) ? xpp.getAttributeValue(tempPosition) : null);
                }

                tempPosition = getAttrPosition(xpp, "strokeAlpha");
                pathModel.setStrokeAlpha(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_STROKE_ALPHA);

                tempPosition = getAttrPosition(xpp, "strokeColor");
                pathModel.setStrokeColor(
                    (tempPosition != -1)
                        ? Utils.getColorFromString(
                            xpp.getAttributeValue(tempPosition), useLightTheme)
                        : DefaultValues.PATH_STROKE_COLOR);

                tempPosition = getAttrPosition(xpp, "strokeLineCap");
                pathModel.setStrokeLineCap(
                    (tempPosition != -1)
                        ? Utils.getLineCapFromString(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_STROKE_LINE_CAP);

                tempPosition = getAttrPosition(xpp, "strokeLineJoin");
                pathModel.setStrokeLineJoin(
                    (tempPosition != -1)
                        ? Utils.getLineJoinFromString(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_STROKE_LINE_JOIN);

                tempPosition = getAttrPosition(xpp, "strokeMiterLimit");
                pathModel.setStrokeMiterLimit(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_STROKE_MITER_LIMIT);

                tempPosition = getAttrPosition(xpp, "strokeWidth");
                pathModel.setStrokeWidth(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_STROKE_WIDTH);

                tempPosition = getAttrPosition(xpp, "trimPathEnd");
                pathModel.setTrimPathEnd(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_TRIM_PATH_END);

                tempPosition = getAttrPosition(xpp, "trimPathOffset");
                pathModel.setTrimPathOffset(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_TRIM_PATH_OFFSET);

                tempPosition = getAttrPosition(xpp, "trimPathStart");
                pathModel.setTrimPathStart(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.PATH_TRIM_PATH_START);

                pathModel.buildPath(useLegacyParser);
                break;
              case "group":
                groupModel = new GroupModel();

                tempPosition = getAttrPosition(xpp, "name");
                groupModel.setName(
                    (tempPosition != -1) ? xpp.getAttributeValue(tempPosition) : null);

                tempPosition = getAttrPosition(xpp, "pivotX");
                groupModel.setPivotX(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.GROUP_PIVOT_X);

                tempPosition = getAttrPosition(xpp, "pivotY");
                groupModel.setPivotY(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.GROUP_PIVOT_Y);

                tempPosition = getAttrPosition(xpp, "rotation");
                groupModel.setRotation(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.GROUP_ROTATION);

                tempPosition = getAttrPosition(xpp, "scaleX");
                groupModel.setScaleX(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.GROUP_SCALE_X);

                tempPosition = getAttrPosition(xpp, "scaleY");
                groupModel.setScaleY(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.GROUP_SCALE_Y);

                tempPosition = getAttrPosition(xpp, "translateX");
                groupModel.setTranslateX(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.GROUP_TRANSLATE_X);

                tempPosition = getAttrPosition(xpp, "translateY");
                groupModel.setTranslateY(
                    (tempPosition != -1)
                        ? Float.parseFloat(xpp.getAttributeValue(tempPosition))
                        : DefaultValues.GROUP_TRANSLATE_Y);

                groupModelStack.push(groupModel);
                break;
              case "clip-path":
                clipPathModel = new ClipPathModel();

                tempPosition = getAttrPosition(xpp, "name");
                clipPathModel.setName(
                    (tempPosition != -1) ? xpp.getAttributeValue(tempPosition) : null);

                tempPosition = getAttrPosition(xpp, "pathData");
                if (xpp.getAttributeValue(tempPosition).startsWith("@string/")) {
                  clipPathModel.setPathData("0");
                  isVector = false;
                } else {
                  clipPathModel.setPathData(
                      (tempPosition != -1) ? xpp.getAttributeValue(tempPosition) : null);
                }

                clipPathModel.buildPath(useLegacyParser);
                break;
              case "shape":
                shapeModelLocal = new ShapeModel();
                buildShapeModelFromVector(xpp, shapeModelLocal);
                break;
            }
            break;
          case XmlPullParser.END_TAG:
            switch (name) {
              case "path":
                if (groupModelStack.size() == 0) {
                  vectorModel.addPathModel(pathModel);
                } else {
                  groupModelStack.peek().addPathModel(pathModel);
                }
                vectorModel.getFullpath().addPath(pathModel.getPath());
                break;
              case "clip-path":
                if (groupModelStack.size() == 0) {
                  vectorModel.addClipPathModel(clipPathModel);
                } else {
                  groupModelStack.peek().addClipPathModel(clipPathModel);
                }
                break;
              case "shape":
                if (groupModelStack.size() == 0) {
                  vectorModel.addShapeModel(shapeModelLocal);
                } else {
                  groupModelStack.peek().addShapeModel(shapeModelLocal);
                }
                shapeModelLocal.getPath();
                if (shapeModelLocal.getPath() != null) {
                  vectorModel.getFullpath().addPath(shapeModelLocal.getPath());
                }
                break;
              case "group":
                GroupModel topGroupModel = groupModelStack.pop();
                if (groupModelStack.size() == 0) {
                  topGroupModel.setParent(null);
                  vectorModel.addGroupModel(topGroupModel);
                } else {
                  topGroupModel.setParent(groupModelStack.peek());
                  groupModelStack.peek().addGroupModel(topGroupModel);
                }
                break;
              case "vector":
                vectorModel.buildTransformMatrices();
                return;
            }
            break;
        }
        event = xpp.next();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void buildShapeModelFromVector(XmlPullParser parser, ShapeModel shapeModelLocal) {
    try {
      int event = parser.getEventType();

      while (event != XmlPullParser.END_DOCUMENT) {
        String name = parser.getName();

        if (event == XmlPullParser.START_TAG) {
          switch (name) {
            case "solid":
              String color = parser.getAttributeValue(null, "color");
              if (color != null) {
                shapeModelLocal.setFillColor(Color.parseColor(color));
              }
              break;
            case "stroke":
              String strokeColor = parser.getAttributeValue(null, "color");
              String strokeWidth = parser.getAttributeValue(null, "width");
              if (strokeColor != null) {
                shapeModelLocal.setStrokeColor(Color.parseColor(strokeColor));
              }
              if (strokeWidth != null) {
                shapeModelLocal.setStrokeWidth(
                    Float.parseFloat(strokeWidth.replace("dp", "").replace("dip", "")));
              }
              break;
            case "corners":
              String radius = parser.getAttributeValue(null, "radius");
              String topLeftRadius = parser.getAttributeValue(null, "topLeftRadius");
              String topRightRadius = parser.getAttributeValue(null, "topRightRadius");
              String bottomLeftRadius = parser.getAttributeValue(null, "bottomLeftRadius");
              String bottomRightRadius = parser.getAttributeValue(null, "bottomRightRadius");
              if (radius != null) {
                shapeModelLocal.setCornerRadius(
                    Float.parseFloat(radius.replace("dp", "").replace("dip", "")));
              }
              if (topLeftRadius != null) {
                shapeModelLocal.setTopLeftRadius(
                    Float.parseFloat(topLeftRadius.replace("dp", "").replace("dip", "")));
              }
              if (topRightRadius != null) {
                shapeModelLocal.setTopRightRadius(
                    Float.parseFloat(topRightRadius.replace("dp", "").replace("dip", "")));
              }
              if (bottomLeftRadius != null) {
                shapeModelLocal.setBottomLeftRadius(
                    Float.parseFloat(bottomLeftRadius.replace("dp", "").replace("dip", "")));
              }
              if (bottomRightRadius != null) {
                shapeModelLocal.setBottomRightRadius(
                    Float.parseFloat(bottomRightRadius.replace("dp", "").replace("dip", "")));
              }
              break;
            case "size":
              String w = parser.getAttributeValue(null, "width");
              if (w != null) {
                shapeModelLocal.setWidth(Float.parseFloat(w.replace("dp", "").replace("dip", "")));
              }
              String h = parser.getAttributeValue(null, "height");
              if (h != null) {
                shapeModelLocal.setHeight(Float.parseFloat(h.replace("dp", "").replace("dip", "")));
              }
              break;
          }
        } else if (event == XmlPullParser.END_TAG && "shape".equals(name)) {
          shapeModelLocal.buildPath();
          break;
        }

        event = parser.next();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private int getAttrPosition(XmlPullParser xpp, String attrName) {
    for (int i = 0; i < xpp.getAttributeCount(); i++) {
      if (xpp.getAttributeName(i).equals(attrName)) {
        return i;
      }
    }
    return -1;
  }

  @Override
  protected void onBoundsChange(Rect bounds) {
    super.onBoundsChange(bounds);

    if (bounds.width() != 0 && bounds.height() != 0) {
      left = bounds.left;
      top = bounds.top;
      width = bounds.width();
      height = bounds.height();

      if (isShape && shapeModel != null) {
        shapeModel.setWidth(width);
        shapeModel.setHeight(height);
        shapeModel.buildPath();
      } else if (vectorModel != null) {
        buildScaleMatrix();
        scaleAllPaths();
        scaleAllStrokes();
      }
    }
  }

  @Override
  public void draw(@NonNull Canvas canvas) {
    if (isShape && shapeModel != null) {
      canvas.save();
      canvas.translate(left, top);
      shapeModel.draw(canvas);
      canvas.restore();
      return;
    }

    if (vectorModel == null) {
      return;
    }

    if (scaleMatrix == null) {
      int temp1 = Utils.dpToPx((int) vectorModel.getWidth());
      int temp2 = Utils.dpToPx((int) vectorModel.getHeight());
      setBounds(0, 0, temp1, temp2);
    }

    setAlpha(Utils.getAlphaFromFloat(vectorModel.getAlpha()));

    if (left != 0 || top != 0) {
      int tempSaveCount = canvas.save();
      canvas.translate(left, top);
      vectorModel.drawPaths(canvas, offsetX, offsetY, scaleX, scaleY);
      canvas.restoreToCount(tempSaveCount);
    } else {
      vectorModel.drawPaths(canvas, offsetX, offsetY, scaleX, scaleY);
    }
  }

  @Override
  public void setAlpha(int i) {
    if (vectorModel != null) {
      vectorModel.setAlpha(Utils.getAlphaFromInt(i));
    }
    if (shapeModel != null) {
      shapeModel.getPaint().setAlpha(i);
    }
  }

  @Override
  public void setColorFilter(ColorFilter colorFilter) {}

  @Override
  public int getOpacity() {
    return PixelFormat.TRANSLUCENT;
  }

  @Override
  public int getIntrinsicWidth() {
    if (isShape && shapeModel != null) {
      return (int) shapeModel.getWidth();
    }
    if (vectorModel != null) {
      return Utils.dpToPx((int) vectorModel.getWidth());
    }
    return 100;
  }

  @Override
  public int getIntrinsicHeight() {
    if (isShape && shapeModel != null) {
      return (int) shapeModel.getHeight();
    }
    if (vectorModel != null) {
      return Utils.dpToPx((int) vectorModel.getHeight());
    }
    return 100;
  }

  private void buildScaleMatrix() {
    scaleMatrix = new Matrix();
    scaleMatrix.postTranslate(
        width / 2 - vectorModel.getViewportWidth() / 2,
        height / 2 - vectorModel.getViewportHeight() / 2);
    float widthRatio = width / vectorModel.getViewportWidth();
    float heightRatio = height / vectorModel.getViewportHeight();
    float ratio = Math.min(widthRatio, heightRatio);
    scaleRatio = ratio;
    scaleMatrix.postScale(ratio, ratio, width / 2, height / 2);
  }

  private void scaleAllPaths() {
    vectorModel.scaleAllPaths(scaleMatrix);
  }

  private void scaleAllStrokes() {
    strokeRatio = Math.min(width / vectorModel.getWidth(), height / vectorModel.getHeight());
    vectorModel.scaleAllStrokeWidth(strokeRatio);
  }

  public Path getFullPath() {
    if (vectorModel != null) {
      return vectorModel.getFullpath();
    }
    return null;
  }

  public GroupModel getGroupModelByName(String name) {
    if (vectorModel == null) return null;
    for (GroupModel groupModel : vectorModel.getGroupModels()) {
      if (Utils.isEqual(groupModel.getName(), name)) {
        return groupModel;
      }
      GroupModel gModel = groupModel.getGroupModelByName(name);
      if (gModel != null) return gModel;
    }
    return null;
  }

  public PathModel getPathModelByName(String name) {
    if (vectorModel == null) return null;
    for (PathModel pathModel : vectorModel.getPathModels()) {
      if (Utils.isEqual(pathModel.getName(), name)) {
        return pathModel;
      }
    }
    for (GroupModel groupModel : vectorModel.getGroupModels()) {
      PathModel pModel = groupModel.getPathModelByName(name);
      if (pModel != null) return pModel;
    }
    return null;
  }

  public ClipPathModel getClipPathModelByName(String name) {
    if (vectorModel == null) return null;
    for (ClipPathModel clipPathModel : vectorModel.getClipPathModels()) {
      if (Utils.isEqual(clipPathModel.getName(), name)) {
        return clipPathModel;
      }
    }
    for (GroupModel groupModel : vectorModel.getGroupModels()) {
      ClipPathModel cModel = groupModel.getClipPathModelByName(name);
      if (cModel != null) return cModel;
    }
    return null;
  }

  public ShapeModel getShapeModelByName(String name) {
    if (vectorModel == null) return null;
    for (ShapeModel shapeModel : vectorModel.getShapeModels()) {
      if (Utils.isEqual(shapeModel.getName(), name)) {
        return shapeModel;
      }
    }
    for (GroupModel groupModel : vectorModel.getGroupModels()) {
      ShapeModel sModel = groupModel.getShapeModelByName(name);
      if (sModel != null) return sModel;
    }
    return null;
  }

  public void update() {
    invalidateSelf();
  }

  public boolean isVector() {
    return isVector;
  }

  public boolean isShape() {
    return isShape;
  }

  public float getScaleRatio() {
    return scaleRatio;
  }

  public float getStrokeRatio() {
    return strokeRatio;
  }

  public Matrix getScaleMatrix() {
    return scaleMatrix;
  }

  public float getOffsetX() {
    return offsetX;
  }

  public void setOffsetX(float offsetX) {
    this.offsetX = offsetX;
    invalidateSelf();
  }

  public float getOffsetY() {
    return offsetY;
  }

  public void setOffsetY(float offsetY) {
    this.offsetY = offsetY;
    invalidateSelf();
  }

  public float getScaleX() {
    return scaleX;
  }

  public void setScaleX(float scaleX) {
    this.scaleX = scaleX;
    invalidateSelf();
  }

  public float getScaleY() {
    return scaleY;
  }

  public void setScaleY(float scaleY) {
    this.scaleY = scaleY;
    invalidateSelf();
  }

  public int getResID() {
    return resID;
  }

  public void setResID(int resID) {
    this.resID = resID;
    try {
      init();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public void setInputStream(InputStream stream) {
    this.vectorStream = stream;
    try {
      init();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  public boolean isUseLegacyParser() {
    return useLegacyParser;
  }

  public void setUseLegacyParser(boolean useLegacyParser) {
    this.useLegacyParser = useLegacyParser;
  }

  public ShapeModel getShapeModel() {
    return shapeModel;
  }
}
