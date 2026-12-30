package pl.skrzynki.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.skrzynki.Data;
import pl.skrzynki.Skins;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
            at = @At("RETURN"))
    private void skrzynki$armor(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
        if (entity != Minecraft.getInstance().player) return;
        if (!(cir.getReturnValue() instanceof HumanoidRenderState state)) return;
        Data d = Data.INSTANCE;
        state.headEquipment = Skins.worn(state.headEquipment, d.showHelmet);
        state.chestEquipment = Skins.worn(state.chestEquipment, d.showChestplate);
        state.legsEquipment = Skins.worn(state.legsEquipment, d.showLeggings);
        state.feetEquipment = Skins.worn(state.feetEquipment, d.showBoots);
    }
}
