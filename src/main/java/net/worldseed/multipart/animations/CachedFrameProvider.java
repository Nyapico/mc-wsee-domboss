package net.worldseed.multipart.animations;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.worldseed.multipart.ModelLoader;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class CachedFrameProvider implements FrameProvider {
    private final Map<Short, Point> interpolationCache;
    private final ModelLoader.AnimationType type;

    public CachedFrameProvider(int length, LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, ModelLoader.AnimationType type) {
        this.interpolationCache = calculateAllTransforms(length, transform, type);
        this.type = type;
    }

    private Map<Short, Point> calculateAllTransforms(double animationTime, LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> t, ModelLoader.AnimationType type) {
        Map<Short, Point> transform = new HashMap<>();
        // animationTime is already in ticks (BoneAnimationImpl.length). 11.5.4 multiplied by 20 again and cached
        // 20x more frames than are ever read (port of the 12.x fix).
        int ticks = (int) animationTime;

        for (int i = 0; i <= ticks; i++) {
            var p = calculateTransform(i, t, type, animationTime);
            if (type == ModelLoader.AnimationType.TRANSLATION) p = p.div(4);
            transform.put((short) i, p);
        }

        return transform;
    }

    private Point calculateTransform(int tick, LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, ModelLoader.AnimationType type, double length) {
        double toInterpolate = tick * 50.0 / 1000;

        if (type == ModelLoader.AnimationType.ROTATION) {
            return Interpolator.interpolateRotation(toInterpolate, transform, length).mul(RotationMul);
        } else if (type == ModelLoader.AnimationType.SCALE) {
            return Interpolator.interpolateScale(toInterpolate, transform, length);
        } else if (type == ModelLoader.AnimationType.TRANSLATION) {
            return Interpolator.interpolateTranslation(toInterpolate, transform, length).mul(TranslationMul);
        }

        return Vec.ZERO;
    }

    @Override
    public Point getFrame(int tick) {
        return interpolationCache.getOrDefault((short) tick, switch (type) {
            case TRANSLATION, ROTATION -> Vec.ZERO;
            case SCALE -> Vec.ONE;
        });
    }
}
