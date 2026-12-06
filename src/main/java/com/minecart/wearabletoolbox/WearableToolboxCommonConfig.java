package com.minecart.wearabletoolbox;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 双端通用配置：是否注册 Curios 的“工具箱”饰品栏。
 */
public final class WearableToolboxCommonConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLE_TOOLBOX_SLOT = BUILDER
            .comment("Enable the Curios \"toolbox\" slot. Requires a game or server restart.")
            .define("enable_toolbox_slot", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private WearableToolboxCommonConfig() {
    }

    public static boolean toolboxSlotEnabled() {
        try {
            return ENABLE_TOOLBOX_SLOT.get();
        } catch (IllegalStateException ignored) {
            return true;
        }
    }
}
