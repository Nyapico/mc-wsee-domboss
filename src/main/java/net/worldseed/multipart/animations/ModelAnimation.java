package net.worldseed.multipart.animations;

import java.util.Set;

public interface ModelAnimation {
    int priority();

    int animationTime();

    String name();

    AnimationHandler.AnimationDirection direction();
    Set<String> getAnimatedBones();

    void setDirection(AnimationHandler.AnimationDirection direction);

    void stop();

    void stop(Set<String> animatedBones);

    void play(boolean resume);

    void tick();

    /** domboss: the loop flag the animation was authored with in Blockbench ("loop" = true). */
    default boolean loops() {
        return true;
    }

    /** domboss: play mode of the next play: true repeats, false holds the last frame. */
    default void setLooping(boolean looping) {
    }

}
