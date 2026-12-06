package com.minecart.wearabletoolbox.common;

import com.minecart.wearabletoolbox.WearableToolbox;
import com.minecart.wearabletoolbox.WearableToolboxCommonConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import top.theillusivec4.curios.api.SlotTypeMessage;

@Mod.EventBusSubscriber(modid = WearableToolbox.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ToolboxSlotRegistration {
    private ToolboxSlotRegistration() {
    }

    /**
     * Curios creates its slot helper later than common setup, so use its official
     * InterModComms entry point. It is processed together with Curios' own slot data.
     */
    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        if (!ModList.get().isLoaded("curios") || !WearableToolboxCommonConfig.toolboxSlotEnabled()) {
            return;
        }
        InterModComms.sendTo("curios", SlotTypeMessage.REGISTER_TYPE,
                () -> new SlotTypeMessage.Builder("toolbox")
                        .priority(101)
                        .size(1)
                        .icon(new ResourceLocation(WearableToolbox.MODID, "slot/empty_toolbox"))
                        .build());
    }
}
