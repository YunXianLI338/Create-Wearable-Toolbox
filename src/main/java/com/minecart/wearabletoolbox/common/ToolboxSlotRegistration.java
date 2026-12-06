package com.minecart.wearabletoolbox.common;

import com.minecart.wearabletoolbox.WearableToolbox;
import com.minecart.wearabletoolbox.WearableToolboxCommonConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import top.theillusivec4.curios.api.SlotTypeMessage;

@EventBusSubscriber(modid = WearableToolbox.MODID, bus = EventBusSubscriber.Bus.MOD)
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
                        .icon(ResourceLocation.fromNamespaceAndPath(WearableToolbox.MODID, "slot/empty_toolbox"))
                        .build());
    }
}
