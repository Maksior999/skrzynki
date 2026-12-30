package pl.skrzynki.mixin;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pl.skrzynki.Skins;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {
    @Unique
    private ItemStack skrzynki$stack;

    // zapamietaj przedmiot, nie zmieniajac go (dzieki temu luk dalej sie naciaga)
    @ModifyVariable(method = "appendItemLayers", at = @At("HEAD"), argsOnly = true)
    private ItemStack skrzynki$remember(ItemStack stack) {
        this.skrzynki$stack = stack;
        return stack;
    }

    // podmien tylko identyfikator modelu
    @ModifyVariable(method = "appendItemLayers", at = @At("STORE"))
    private Identifier skrzynki$model(Identifier original) {
        ItemStack stack = this.skrzynki$stack;
        if (stack == null) return original;
        Identifier current = stack.get(DataComponents.ITEM_MODEL);
        if (current != null && current.getNamespace().equals("skrzynki")) return original;
        Identifier skin = Skins.modelFor(stack);
        return skin != null ? skin : original;
    }
}
