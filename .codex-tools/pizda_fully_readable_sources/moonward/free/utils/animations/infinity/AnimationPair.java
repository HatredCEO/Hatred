package moonward.free.utils.animations.infinity;

import moonward.free.utils.animations.Easing;

public class AnimationPair {
   public final InfinityAnimation infinityAnimation;
   public final InfinityAnimation infinityAnimation2;

   public AnimationPair() {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_1);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_1);
   }

   public AnimationPair(Easing yawEasing, Easing pitchEasing) {
      this.infinityAnimation = new InfinityAnimation(Easing.VALUE_1);
      this.infinityAnimation2 = new InfinityAnimation(Easing.VALUE_1);
      this.getInfinityAnimation(yawEasing, pitchEasing);
   }

   public float getInfinityAnimation(float yaw, long duration) {
      return this.infinityAnimation.setTimestamp((double)yaw, duration);
   }

   public float getInfinityAnimation2(float pitch, long duration) {
      return this.infinityAnimation2.setTimestamp((double)pitch, duration);
   }

   public float getInfinityAnimation() {
      return this.infinityAnimation.getDoubleValue3();
   }

   public float getInfinityAnimation2() {
      return this.infinityAnimation2.getDoubleValue3();
   }

   public boolean isInfinityAnimation() {
      return this.infinityAnimation.isFlag() || this.infinityAnimation2.isFlag();
   }

   public void getInfinityAnimation(Easing yawEasing, Easing pitchEasing) {
      this.infinityAnimation.setEasing(yawEasing);
      this.infinityAnimation2.setEasing(pitchEasing);
   }
}
