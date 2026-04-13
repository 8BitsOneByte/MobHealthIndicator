package org.exmple.mobhealthindicator.mixin.client;

import org.exmple.mobhealthindicator.client.KeyBindingRegistry;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void mobhealthindicator$injectHealthNameTag(T entity, S state, float tickDelta, CallbackInfo ci) {
        if (!KeyBindingRegistry.isHealthNameTagOverrideEnabled()) {
            return;
        }

        if (entity instanceof LivingEntity livingEntity) {
            if (state.distanceToCameraSq >= 4096.0) {
                return;
            }

            float health = Math.max(0.0F, livingEntity.getHealth());
            float maxHealth = Math.max(0.1F, livingEntity.getMaxHealth());
            int healthRounded = Math.round(health);
            int maxHealthRounded = Math.round(maxHealth);
            String healthText = Math.abs(health - healthRounded) < 0.05F ? Integer.toString(healthRounded) : String.format(java.util.Locale.ROOT, "%.1f", health);
            String maxHealthText = Math.abs(maxHealth - maxHealthRounded) < 0.05F ? Integer.toString(maxHealthRounded) : String.format(java.util.Locale.ROOT, "%.1f", maxHealth);
            state.nameTag = Component.literal(healthText + "/" + maxHealthText);
            Vec3 nameTagAttachment = livingEntity.getAttachments().getNullable(EntityAttachment.NAME_TAG, 0, livingEntity.getYRot(tickDelta));
            if (nameTagAttachment != null) {
                state.nameTagAttachment = nameTagAttachment;
            }
        }
    }
}

