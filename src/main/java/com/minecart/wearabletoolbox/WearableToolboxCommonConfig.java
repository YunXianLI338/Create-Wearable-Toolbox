package com.minecart.wearabletoolbox;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 双端通用配置：是否注册 Curios 的“工具箱”饰品栏。
 *
 * <p>关闭后服务端与客户端都会把该槽位从 Curios 的槽位表中移除，
 * 需要重启游戏/服务器生效。</p>
 */
public final class WearableToolboxCommonConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_TOOLBOX_SLOT = BUILDER
            .comment("是否启用 Curios 的“工具箱”饰品栏。关闭后需要重启游戏或服务器。")
            .define("启用工具箱饰品栏", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private WearableToolboxCommonConfig() {
    }

    public static boolean toolboxSlotEnabled() {
        try {
            return ENABLE_TOOLBOX_SLOT.get();
        } catch (IllegalStateException ignored) {
            // 配置尚未加载时保持默认行为，避免数据重载早期调用直接崩溃。
            return true;
        }
    }
}
