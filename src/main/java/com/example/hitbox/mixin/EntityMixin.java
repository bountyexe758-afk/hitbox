package com.example.hitbox.mixin;

import com.example.hitbox.HitboxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true)
    private void hitbox$expand(CallbackInfoReturnable<Float> cir) {
        if (!HitboxConfig.enabled) return;
        Entity self = (Entity) (Object) this;
        if (self == Minecraft.getInstance().player) return;

        boolean applies = switch (HitboxConfig.target) {
            case PLAYERS -> self instanceof Player;
            case LIVING -> self instanceof LivingEntity;
            case ALL -> true;
        };
        if (applies) cir.setReturnValue(HitboxConfig.size);
    }
}
