package com.minecart.wearabletoolbox.common;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Curios 的可选兼容层。
 *
 * <p>只有确认 Curios 已加载后才会调用本类；未安装 Curios 时，引用 Curios 类型的
 * 方法不会被执行，类也不会被提前加载。</p>
 */
final class CuriosCompat {
    private CuriosCompat() {
    }

    @Nullable
    static EquippedToolbox findBody(Player player) {
        List<EquippedToolbox> all = findAllBodies(player);
        return all.isEmpty() ? null : all.get(0);
    }

    @Nullable
    static EquippedToolbox findBodyAt(Player player, int slot) {
        ItemStack stack = getBody(player, slot);
        return ToolboxItems.isToolbox(stack) ? new EquippedToolbox(stack, slot) : null;
    }

    static List<EquippedToolbox> findAllBodies(Player player) {
        List<EquippedToolbox> result = new ArrayList<>();
        // Curios 5.x 返回 LazyOptional，这里统一转成 Optional。
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return result;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(EquippedToolbox.CURIO_SLOT);
        if (handler.isEmpty()) {
            return result;
        }

        IDynamicStackHandler stacks = handler.get().getStacks();
        for (int slot = 0; slot < stacks.getSlots(); slot++) {
            ItemStack stack = stacks.getStackInSlot(slot);
            if (ToolboxItems.isToolbox(stack)) {
                result.add(new EquippedToolbox(stack, slot));
            }
        }
        return result;
    }

    static void setBody(Player player, int slot, ItemStack stack) {
        // Curios 5.x 返回 LazyOptional，这里统一转成 Optional。
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(EquippedToolbox.CURIO_SLOT);
        if (handler.isEmpty()) {
            return;
        }
        IDynamicStackHandler stacks = handler.get().getStacks();
        if (slot >= 0 && slot < stacks.getSlots()) {
            stacks.setStackInSlot(slot, stack);
        }
    }

    static ItemStack getBody(Player player, int slot) {
        // Curios 5.x 返回 LazyOptional，这里统一转成 Optional。
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(EquippedToolbox.CURIO_SLOT);
        if (handler.isEmpty()) {
            return ItemStack.EMPTY;
        }
        IDynamicStackHandler stacks = handler.get().getStacks();
        return slot >= 0 && slot < stacks.getSlots() ? stacks.getStackInSlot(slot) : ItemStack.EMPTY;
    }

    /**
     * Curios 的“隐藏饰品”开关在当前槽位上是否允许渲染。
     *
     * <p>没有对应槽位或数据时返回 {@code true}，避免因为数据缺失误把模型藏掉。</p>
     */
    static boolean isBodySlotVisible(Player player, int slot) {
        // Curios 5.x 返回 LazyOptional，这里统一转成 Optional。
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return true;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(EquippedToolbox.CURIO_SLOT);
        if (handler.isEmpty()) {
            return true;
        }
        var renders = handler.get().getRenders();
        return renders.size() <= slot || renders.get(slot);
    }

    static List<EquippedToolbox> findAllCurios(Player player, String slotId, int offset) {
        List<EquippedToolbox> result = new ArrayList<>();
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return result;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(slotId);
        if (handler.isEmpty()) {
            return result;
        }
        IDynamicStackHandler stacks = handler.get().getStacks();
        for (int slot = 0; slot < stacks.getSlots(); slot++) {
            ItemStack stack = stacks.getStackInSlot(slot);
            if (ToolboxItems.isToolbox(stack)) {
                result.add(new EquippedToolbox(stack, offset + slot));
            }
        }
        return result;
    }

    @Nullable
    static EquippedToolbox findCurioAt(Player player, String slotId, int slot, int offset) {
        ItemStack stack = getCurio(player, slotId, slot);
        return ToolboxItems.isToolbox(stack) ? new EquippedToolbox(stack, offset + slot) : null;
    }

    static void setCurio(Player player, String slotId, int slot, ItemStack stack) {
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(slotId);
        if (handler.isEmpty()) {
            return;
        }
        IDynamicStackHandler stacks = handler.get().getStacks();
        if (slot >= 0 && slot < stacks.getSlots()) {
            stacks.setStackInSlot(slot, stack);
        }
    }

    static ItemStack getCurio(Player player, String slotId, int slot) {
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(slotId);
        if (handler.isEmpty()) {
            return ItemStack.EMPTY;
        }
        IDynamicStackHandler stacks = handler.get().getStacks();
        return slot >= 0 && slot < stacks.getSlots() ? stacks.getStackInSlot(slot) : ItemStack.EMPTY;
    }

    static boolean isCurioSlotVisible(Player player, String slotId, int slot) {
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
        if (curios.isEmpty()) {
            return true;
        }
        Optional<ICurioStacksHandler> handler = curios.get().getStacksHandler(slotId);
        if (handler.isEmpty()) {
            return true;
        }
        var renders = handler.get().getRenders();
        return renders.size() <= slot || renders.get(slot);
    }
}
