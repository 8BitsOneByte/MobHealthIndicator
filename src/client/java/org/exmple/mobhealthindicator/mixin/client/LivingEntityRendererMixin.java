package org.exmple.mobhealthindicator.mixin.client;

import org.exmple.mobhealthindicator.client.KeyBindingRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.scores.Team;
import net.minecraft.world.scores.Team.Visibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity> {

    @Inject(method = "shouldShowName", at = @At("HEAD"), cancellable = true)
    private void mobhealthindicator$showHealthTagsThroughInvisibility(T livingEntity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        if (!KeyBindingRegistry.isHealthNameTagOverrideEnabled()) {
            return;
        }

        if (livingEntity.isDiscrete()) {
            if (distanceSq >= 1024.0) {
                cir.setReturnValue(false);
                return;
            }
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer localPlayer = minecraft.player;
        if (localPlayer == null) {
            cir.setReturnValue(false);
            return;
        }

        if (livingEntity != localPlayer) {
            Team team = livingEntity.getTeam();
            Team localTeam = localPlayer.getTeam();
            if (team != null) {
                Visibility visibility = team.getNameTagVisibility();
                switch (visibility) {
                    case ALWAYS -> {
                        cir.setReturnValue(true);
                        return;
                    }
                    case NEVER -> {
                        cir.setReturnValue(false);
                        return;
                    }
                    case HIDE_FOR_OTHER_TEAMS -> {
                        cir.setReturnValue(localTeam == null || team.isAlliedTo(localTeam));
                        return;
                    }
                    case HIDE_FOR_OWN_TEAM -> {
                        cir.setReturnValue(localTeam == null || !team.isAlliedTo(localTeam));
                        return;
                    }
                    default -> {
                        cir.setReturnValue(true);
                        return;
                    }
                }
            }
        }

        cir.setReturnValue(Minecraft.renderNames() && livingEntity != minecraft.getCameraEntity() && !livingEntity.isVehicle());
    }
}


