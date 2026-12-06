package com.minecart.wearabletoolbox.common;

import com.minecart.wearabletoolbox.WearableToolbox;
import com.minecart.wearabletoolbox.WearableToolboxConfig;
import com.minecart.wearabletoolbox.mixin.ToolboxBlockEntityAccess;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlock;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxInventory;
import com.simibubi.create.content.equipment.toolbox.ToolboxMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.apache.commons.lang3.mutable.MutableBoolean;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 可穿戴工具箱的菜单。
 *
 * <p>Create 的 {@link ToolboxMenu} 以 {@link ToolboxBlockEntity} 为内容载体。这里用一个
 * 不放进世界的虚拟方块实体来复用它的 8 隔间 / 4 槽布局、快速移动、过滤器与
 * {@code ToolboxScreen} 的全部外观；真正的物品数据保存在胸甲栏工具箱物品的
 * {@code create:toolbox_inventory} 组件里，菜单关闭时写回胸甲栏。</p>
 */
public class WearableToolboxMenu extends ToolboxMenu {
    private final int curioSlot;
    private final int inventorySlot;
    private final UUID toolboxId;
    private final Map<Integer, Integer> boundCountsAtOpen = new java.util.HashMap<>();

    /**
     * 客户端构造器：从网络缓冲区读取被打开的工具箱物品栈。
     */
    public WearableToolboxMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extraData) {
        super(WearableToolbox.TOOLBOX_MENU.get(), id, inventory, extraData);
        this.curioSlot = -1;
        this.inventorySlot = -1;
        this.toolboxId = null;
    }

    /**
     * 服务端构造器：工具箱来自原版胸甲栏。
     */
    public WearableToolboxMenu(int id, Inventory inventory, ItemStack stack) {
        this(id, inventory, stack, -1);
    }

    /**
     * 服务端构造器：curioSlot 为 -1 表示原版胸甲栏，否则是 Curios body 槽位下标。
     */
    public WearableToolboxMenu(int id, Inventory inventory, ItemStack stack, int curioSlot) {
        this(id, inventory, stack, curioSlot, -1);
    }

    /**
     * 服务端构造器：inventorySlot >= 0 表示工具箱来自物品栏；否则按 curioSlot 取装备槽。
     */
    public WearableToolboxMenu(int id, Inventory inventory, ItemStack stack, int curioSlot, int inventorySlot) {
        super(WearableToolbox.TOOLBOX_MENU.get(), id, inventory, createVirtualBlockEntity(stack, inventory.player));
        this.curioSlot = curioSlot;
        this.inventorySlot = inventorySlot;
        this.toolboxId = stack.get(AllDataComponents.TOOLBOX_UUID);
        if (inventory.player instanceof ServerPlayer serverPlayer && toolboxId != null) {
            ToolboxInventory current = ((ToolboxBlockEntityAccess) (Object) contentHolder)
                    .wearableToolbox$inventory();
            boundCountsAtOpen.putAll(WearableToolboxBindings.snapshotBoundCounts(
                    serverPlayer, toolboxId, curioSlot, inventorySlot, current
            ));
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    protected ToolboxBlockEntity createOnClient(RegistryFriendlyByteBuf extraData) {
        ItemStack stack = ItemStack.STREAM_CODEC.decode(extraData);
        return createVirtualBlockEntity(stack, Minecraft.getInstance().player);
    }

    public static ToolboxBlockEntity createVirtualBlockEntity(ItemStack stack, Player player) {
        Block block = ToolboxItems.isToolbox(stack)
                ? ((BlockItem) stack.getItem()).getBlock()
                : AllBlocks.TOOLBOXES.get(DyeColor.BROWN).get();
        BlockState state = block.defaultBlockState();

        ToolboxBlockEntity blockEntity = new VirtualToolboxBlockEntity(state);
        if (player != null) {
            blockEntity.setLevel(player.level());
        }
        blockEntity.readInventory(stack.get(AllDataComponents.TOOLBOX_INVENTORY));

        UUID uniqueId = stack.get(AllDataComponents.TOOLBOX_UUID);
        if (uniqueId != null) {
            blockEntity.setUniqueId(uniqueId);
        }

        // 虚拟方块实体不会 tick，直接把盖子/抽屉置于打开状态，避免界面里显示成关着。
        blockEntity.lid.startWithValue(1);
        blockEntity.drawers.startWithValue(1);
        return blockEntity;
    }

    /**
     * 打开玩家身上（胸甲栏或 Curios 胸饰栏）的工具箱。
     */
    public static void openFor(Player player) {
        openFor(player, EquippedToolbox.find(player));
    }

    /**
     * 打开指定来源的工具箱；source 为 null 时什么都不做。
     */
    public static void openFor(Player player, EquippedToolbox source) {
        if (player.level().isClientSide || source == null) {
            return;
        }

        ItemStack stack = source.stack();
        if (!stack.has(AllDataComponents.TOOLBOX_UUID)) {
            stack.set(AllDataComponents.TOOLBOX_UUID, UUID.randomUUID());
            if (source.inventorySlot() >= 0) {
                // 物品栏来源的 stack 就是栏位里的活对象，改组件即可；再 setItem 一次会让客户端
                // 在界面打开期间收到一次多余的槽位替换，出现“拿一次失败、第二次多一个工具箱”。
                player.getInventory().setChanged();
            } else {
                EquippedToolbox.set(player, source.curioSlot(), source.inventorySlot(), stack);
            }
        }

        int curioSlot = source.curioSlot();
        int inventorySlot = source.inventorySlot();
        player.openMenu(
                new net.minecraft.world.SimpleMenuProvider(
                        (id, inventory, p) -> new WearableToolboxMenu(id, inventory, stack, curioSlot, inventorySlot),
                        stack.getHoverName()),
                buffer -> ItemStack.STREAM_CODEC.encode(buffer, stack)
        );
    }

    /**
     * 用服务端发来的最新工具箱物品重建当前菜单的虚拟库存。
     * 过滤器不是真实槽位，只改服务端不会让已经打开的界面刷新。
     */
    public void refreshFromStack(ItemStack stack) {
        contentHolder.readInventory(stack.get(AllDataComponents.TOOLBOX_INVENTORY));
    }

    private ItemStack sourceStack(Player player) {
        if (inventorySlot >= 0) {
            return player.getInventory().getItem(inventorySlot);
        }
        return curioSlot >= 0
                ? CuriosCompat.getBody(player, curioSlot)
                : player.getItemBySlot(EquipmentSlot.CHEST);
    }

    private void setSourceStack(Player player, ItemStack stack) {
        if (inventorySlot >= 0) {
            player.getInventory().setItem(inventorySlot, stack);
        } else if (curioSlot >= 0) {
            CuriosCompat.setBody(player, curioSlot, stack);
        } else {
            player.setItemSlot(EquipmentSlot.CHEST, stack);
        }
    }

    /**
     * 点击空的过滤器槽位时，Create 会清空该隔间的过滤器；但过滤器不是普通槽位，
     * 不会触发 vanilla 的槽位变更同步，因此这里主动把物品写回装备槽并发给客户端。
     */
    @Override
    public void clicked(int index, int flags, ClickType type, Player player) {
        ItemStack before = index >= 0 && index < 32 ? getFilter(index / 4).copy() : ItemStack.EMPTY;
        super.clicked(index, flags, type, player);

        if (player.level().isClientSide || index < 0 || index >= 32) {
            return;
        }

        if (ItemStack.matches(before, getFilter(index / 4))) {
            return;
        }

        ItemStack stack = sourceStack(player);
        if (ToolboxItems.isToolbox(stack)) {
            writeToEquipped(contentHolder, stack);
        }
    }

    @Override
    protected void saveData(ToolboxBlockEntity contentHolder) {
        if (player == null || player.level().isClientSide) {
            return;
        }

        ItemStack stack = sourceStack(player);
        if (!ToolboxItems.isToolbox(stack)) {
            return;
        }

        // 玩家可能在界面打开期间换掉了这个工具箱。
        UUID currentId = stack.get(AllDataComponents.TOOLBOX_UUID);
        if (toolboxId != null && !toolboxId.equals(currentId)) {
            return;
        }

        writeToEquipped(contentHolder, stack);
        if (player instanceof ServerPlayer serverPlayer && toolboxId != null) {
            ToolboxInventory current = ((ToolboxBlockEntityAccess) (Object) contentHolder)
                    .wearableToolbox$inventory();
            WearableToolboxBindings.dropManualDeposits(
                    serverPlayer, toolboxId, curioSlot, inventorySlot, current, boundCountsAtOpen
            );
        }
    }

    /**
     * 把菜单里的库存写回工具箱物品组件，再放回原装备槽。
     */
    private void writeToEquipped(ToolboxBlockEntity contentHolder, ItemStack stack) {
        CompoundTag saved = contentHolder.saveWithoutMetadata(player.level().registryAccess());
        ToolboxInventory inventory = new ToolboxInventory(null);
        inventory.deserializeNBT(player.level().registryAccess(), saved.getCompound("Inventory"));

        stack.set(AllDataComponents.TOOLBOX_INVENTORY, inventory);
        if (!stack.has(AllDataComponents.TOOLBOX_UUID)) {
            stack.set(AllDataComponents.TOOLBOX_UUID, UUID.randomUUID());
        }
        if (curioSlot >= 0) {
            setSourceStack(player, stack);
        } else if (inventorySlot >= 0) {
            // 物品栏来源直接改活 stack 的组件即可，不再覆盖栏位；覆盖会在界面打开期间
            // 触发一次多余的客户端槽位替换，表现为第一次拿取失败、第二次出现两个工具箱。
            player.getInventory().setChanged();
        } else {
            player.setItemSlot(EquipmentSlot.CHEST, stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            WearableToolboxBindings.syncToolbox(serverPlayer, curioSlot, inventorySlot, stack);
        }
    }

    /**
     * 把玩家背包里能放进工具箱的物品全部存入当前打开的工具箱。
     */
    public static void depositAll(ServerPlayer player) {
        if (player.containerMenu instanceof WearableToolboxMenu menu) {
            ToolboxInventory inventory = ((ToolboxBlockEntityAccess) (Object) menu.contentHolder)
                    .wearableToolbox$inventory();
            if (!depositInto(player, inventory)) {
                return;
            }
            // 与 Create 的 ToolboxDisposeAllPacket 一致：先解除绑定，防止 tick 又把物品补回快捷栏。
            WearableToolboxBindings.clearForDeposit(player);

            ItemStack stack = menu.sourceStack(player);
            if (ToolboxItems.isToolbox(stack)) {
                menu.writeToEquipped(menu.contentHolder, stack);
            }
            player.getInventory().setChanged();
            menu.broadcastChanges();
            return;
        }

        // 径向菜单没有 containerMenu，依次操作所有可用的穿戴版工具箱。
        // 物品栏工具箱是否可打开是客户端配置；服务端不能据此排除它们，否则客户端
        // 用物品栏工具箱打开菜单后点“收回”会变成空操作。
        List<EquippedToolbox> boxes = EquippedToolbox.findAllIncludingInventory(player);
        if (boxes.isEmpty()) {
            return;
        }

        boolean changed = false;
        for (EquippedToolbox equipped : boxes) {
            ItemStack stack = equipped.stack();
            ToolboxInventory inventory = stack.get(AllDataComponents.TOOLBOX_INVENTORY);
            if (inventory == null || !depositInto(player, inventory)) {
                continue;
            }

            stack.set(AllDataComponents.TOOLBOX_INVENTORY, inventory);
            if (!stack.has(AllDataComponents.TOOLBOX_UUID)) {
                stack.set(AllDataComponents.TOOLBOX_UUID, UUID.randomUUID());
            }
            EquippedToolbox.set(player, equipped.curioSlot(), equipped.inventorySlot(), stack);
            WearableToolboxBindings.syncToolbox(
                    player, equipped.curioSlot(), equipped.inventorySlot(), stack);
            changed = true;
        }

        if (changed) {
            WearableToolboxBindings.clearForDeposit(player);
            player.getInventory().setChanged();
        }
    }

    private static boolean depositInto(ServerPlayer player, ToolboxInventory inventory) {
        MutableBoolean changed = new MutableBoolean(false);
        inventory.inLimitedMode(handler -> {
            for (int slot = 0; slot < 36; slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(handler, stack, false);
                if (remainder.getCount() != stack.getCount()) {
                    player.getInventory().setItem(slot, remainder);
                    changed.setTrue();
                }
            }
        });
        return changed.isTrue();
    }

    @Override
    public boolean stillValid(Player player) {
        return player == this.player && player.isAlive();
    }

    /**
     * 不进入世界的工具箱方块实体。只用于承载菜单/界面的库存与颜色。
     */
    private static class VirtualToolboxBlockEntity extends ToolboxBlockEntity {
        private final DyeColor color;

        private VirtualToolboxBlockEntity(BlockState state) {
            super(AllBlockEntityTypes.TOOLBOX.get(), new BlockPos(0, -1000, 0), state);
            this.color = state.getBlock() instanceof ToolboxBlock toolbox ? toolbox.getColor() : DyeColor.BROWN;
        }

        @Override
        public DyeColor getColor() {
            // 虚拟方块实体没有真实世界坐标，不能靠 getBlockState() 取颜色。
            return color;
        }

        @Override
        public void sendData() {
            // 没有真实方块，不需要向客户端同步方块实体。
        }

        @Override
        public void notifyUpdate() {
            // 没有真实方块，不需要标记区块/方块更新。
        }

        @Override
        public boolean canPlayerUse(Player player) {
            return true;
        }
    }
}
