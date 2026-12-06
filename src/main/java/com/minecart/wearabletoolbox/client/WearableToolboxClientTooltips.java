package com.minecart.wearabletoolbox.client;

import com.minecart.wearabletoolbox.WearableToolbox;
import com.minecart.wearabletoolbox.WearableToolboxCommonConfig;
import com.minecart.wearabletoolbox.common.ToolboxItems;
import com.simibubi.create.AllKeys;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * 工具箱物品的操作提示。
 *
 * <p>按键名全部从实际 {@code KeyMapping} 读取：V 是模组自己的打开键，
 * Alt 是 Create 的“工具箱”键，Shift 是原版的潜行键。玩家改键后 tooltip 会跟着变。</p>
 */
@Mod.EventBusSubscriber(modid = WearableToolbox.MODID, value = Dist.CLIENT)
public final class WearableToolboxClientTooltips {
    private WearableToolboxClientTooltips() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!ToolboxItems.isToolbox(event.getItemStack())) {
            return;
        }

        Component openKey = WearableToolboxClient.OPEN_TOOLBOX.getTranslatedKeyMessage();
        Component altKey = AllKeys.TOOLBELT.getKeybind().getTranslatedKeyMessage();
        Component shiftKey = Minecraft.getInstance().options.keyShift.getTranslatedKeyMessage();

        boolean toolboxSlot = ModList.get().isLoaded("curios")
                && WearableToolboxCommonConfig.toolboxSlotEnabled();
        event.getToolTip().add(Component.translatable(toolboxSlot
                        ? "tooltip.wearable_toolbox.equip_with_slot"
                        : "tooltip.wearable_toolbox.equip")
                .withStyle(ChatFormatting.GRAY));
        event.getToolTip().add(Component.translatable("tooltip.wearable_toolbox.open", openKey)
                .withStyle(ChatFormatting.DARK_GRAY));
        event.getToolTip().add(Component.translatable("tooltip.wearable_toolbox.alt", altKey)
                .withStyle(ChatFormatting.DARK_GRAY));
        event.getToolTip().add(Component.translatable("tooltip.wearable_toolbox.quick_equip", shiftKey)
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
