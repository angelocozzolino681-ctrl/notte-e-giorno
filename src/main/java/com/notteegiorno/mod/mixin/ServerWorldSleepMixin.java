package com.notteegiorno.mod.mixin;

import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ServerWorld.class)
public abstract class ServerWorldSleepMixin {

    @Shadow
    public abstract void setTimeOfDay(long timeOfDay);

    @Shadow
    public abstract long getTimeOfDay();

    @Unique
    private boolean notteegiorno$transitionActive = false;

    @Unique
    private long notteegiorno$targetDayTime = 0L;

    @Inject(method = "wakeSleepingPlayers()V", at = @At("HEAD"), cancellable = true, require = 0)
    private void notteegiorno$smoothWake(CallbackInfo ci) {
        ServerWorld world = (ServerWorld) (Object) this;
        long currentDayTime = world.getTimeOfDay() % 24000L;

        if (currentDayTime >= 12500L || currentDayTime < 1000L) {
            long baseDay = (world.getTimeOfDay() / 24000L) * 24000L;
            this.notteegiorno$targetDayTime = baseDay + (currentDayTime >= 12500L ? 24000L + 1000L : 1000L);
            this.notteegiorno$transitionActive = true;
            ci.cancel();
        }
    }

    @Inject(
        method = "tick(Ljava/util/function/BooleanSupplier;)V",
        at = @At("TAIL"),
        require = 0
    )
    private void notteegiorno$tickTransition(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        if (!this.notteegiorno$transitionActive) {
            return;
        }

        long current = this.getTimeOfDay();
        long step = 120L;

        if (current + step >= this.notteegiorno$targetDayTime) {
            this.setTimeOfDay(this.notteegiorno$targetDayTime);
            this.notteegiorno$transitionActive = false;
        } else {
            this.setTimeOfDay(current + step);
        }
    }
}
            
