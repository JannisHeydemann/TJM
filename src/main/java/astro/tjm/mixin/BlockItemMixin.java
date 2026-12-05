package astro.tjm.mixin;

import astro.tjm.config.TheJourneyMattersConfig;
import astro.tjm.config.TheJourneyMattersConfigManager;
import astro.tjm.rules.NetherRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(BlockItem.class)
public class BlockItemMixin {
    @Inject(at = @At("HEAD"), method = "place", cancellable = true)
    private void tjm$preventIceInNether(
            BlockPlaceContext placeContext,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        BlockItem blockItem = (BlockItem) (Object) this;
        TheJourneyMattersConfig config = TheJourneyMattersConfigManager.getConfig();

        if (placeContext.getLevel().dimension() != Level.NETHER) {
            return;
        }

        String blockId = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()).toString();
        if (NetherRules.isDisallowed(config.disallowedNetherBlocks, blockId)) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(at = @At("HEAD"), method = "place", cancellable = true)
    private void tjm$netherMaxHeight(
            BlockPlaceContext placeContext,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        Level world = placeContext.getLevel();
        Player player = placeContext.getPlayer();
        TheJourneyMattersConfig config = TheJourneyMattersConfigManager.getConfig();

        if (world.dimension() == Level.NETHER) {
            BlockPos targetPos = placeContext.getClickedPos();
            int maxHeight = config.maxBuildHeight;

            if (NetherRules.exceedsBuildHeight(targetPos.getY(), maxHeight)) {
                if (player != null) {
                    player.sendOverlayMessage(
                            Component.translatable("tjm.nether.maxheight", maxHeight)
                    );
                }
				cir.setReturnValue(InteractionResult.FAIL);
            }
        }
    }
}