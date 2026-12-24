package net.clasher.menu.mixin;

import net.minecraft.client.gui.components.PlayerSkinWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerSkinWidget.class)
public interface SkinWidgetAccessor {
    @Accessor("rotationX") void clasher$setRotationX(float value);
    @Accessor("rotationY") void clasher$setRotationY(float value);
}
