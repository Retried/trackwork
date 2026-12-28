package edn.stratodonut.trackwork;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class TrackCreativeTabs {
    // The name is also the key of the title: itemGroup.trackwork
    public static final CreativeModeTab BASE_CREATIVE_TAB = new CreativeModeTab(TrackworkMod.MOD_ID) {
        @Override
        public @NotNull ItemStack makeIcon() {
            return TrackBlocks.SIMPLE_WHEEL_PART.asStack();
        }
    };
}
