package net.vg.sagittary.mixin.client;

//? if >=26.1 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.vg.sagittary.client.QuiverBackState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class QuiverBackStateMixin implements QuiverBackState {
    @Unique private int sagittary$arrows = -1;
    @Override public int sagittary$quiverArrows() { return sagittary$arrows; }
    @Override public void sagittary$quiverArrows(int arrows) { sagittary$arrows = arrows; }
}
//? } else {
/*/^* The player render state exists from 26.1; older versions read the player directly. *^/
public abstract class QuiverBackStateMixin {}
*///? }
