package net.worldseed.multipart.animations;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Blockbench keyframe interpolation for one channel (rotation / translation / scale), per component.
 * <ul>
 *   <li><b>step</b>: hold the value leaving the start keyframe until the next keyframe</li>
 *   <li><b>linear</b>: straight lerp between the two keyframes around {@code time}</li>
 *   <li><b>catmullrom</b>: uniform Catmull-Rom through the 4-keyframe neighbourhood, clamped at the ends.
 *       A segment is smooth if either end keyframe is catmullrom (as in Blockbench)</li>
 * </ul>
 * Rotations are interpolated on their Euler components like Blockbench (no slerp). Bezier keyframes are treated
 * as linear (their handles are not exported). Before the first / after the last keyframe the value is held.
 *
 * <p>domboss: ported from WorldSeedEntityEngine 12.x (Apache-2.0, commits 1c638d5 and e82e2e9) onto 11.5.4.
 * 11.5.4 treated every non-linear keyframe as a two-point slerp, so step and catmullrom both came out wrong.</p>
 */
public class Interpolator {

    static Point interpolateRotation(double time, LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, double animationTime) {
        return interpolate(time, transform, Vec.ZERO);
    }

    static Point interpolateTranslation(double time, LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, double animationTime) {
        return interpolate(time, transform, Vec.ZERO);
    }

    public static Point interpolateScale(double time, LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, double animationTime) {
        return interpolate(time, transform, Vec.ONE);
    }

    private static Point interpolate(double time, LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, Point fallback) {
        if (transform.isEmpty()) return fallback;
        List<Double> times = new ArrayList<>(transform.keySet()); // insertion order == ascending keyframe time
        int n = times.size();

        int i = 0;
        while (i + 1 < n && times.get(i + 1) <= time) i++;

        if (time <= times.get(0)) return pre(transform, times.get(0), time);
        if (i >= n - 1) return post(transform, times.get(n - 1), time);

        BoneAnimationImpl.PointInterpolation a = transform.get(times.get(i));
        BoneAnimationImpl.PointInterpolation b = transform.get(times.get(i + 1));
        double ta = times.get(i), tb = times.get(i + 1);
        double alpha = tb == ta ? 0 : (time - ta) / (tb - ta);

        Vec start = post(transform, ta, time);
        if ("step".equals(a.lerp())) return start;

        Vec end = pre(transform, tb, time);
        if ("catmullrom".equals(a.lerp()) || "catmullrom".equals(b.lerp())) {
            Vec before = post(transform, times.get(Math.max(0, i - 1)), time);
            Vec after = pre(transform, times.get(Math.min(n - 1, i + 2)), time);
            return catmullRom(before, start, end, after, alpha);
        }
        return start.lerp(end, alpha);
    }

    /** Value approaching a keyframe (its first data point). */
    private static Vec pre(LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, double key, double time) {
        return transform.get(key).p().evaluate(time).asVec();
    }

    /** Value leaving a keyframe (its second data point on a discontinuous keyframe, else the same). */
    private static Vec post(LinkedHashMap<Double, BoneAnimationImpl.PointInterpolation> transform, double key, double time) {
        return transform.get(key).post().evaluate(time).asVec();
    }

    /** Uniform Catmull-Rom through p1..p2 with neighbours p0, p3. */
    static Vec catmullRom(Vec p0, Vec p1, Vec p2, Vec p3, double t) {
        return new Vec(cr(p0.x(), p1.x(), p2.x(), p3.x(), t),
                cr(p0.y(), p1.y(), p2.y(), p3.y(), t),
                cr(p0.z(), p1.z(), p2.z(), p3.z(), t));
    }

    private static double cr(double p0, double p1, double p2, double p3, double t) {
        double t2 = t * t, t3 = t2 * t;
        return 0.5 * ((2 * p1)
                + (-p0 + p2) * t
                + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2
                + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
    }
}
