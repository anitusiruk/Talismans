package net.samdwu.qitalisman.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FuelCrucibleEntity extends BlockEntity {

    // NEW: Track the burning heat inside the crucible
    private int internalBurnTime = 0;

    public FuelCrucibleEntity( BlockPos pPos, BlockState pBlockState) {
        super(blockentities.FUEL_CRUCIBLE_BE.get(),pPos, pBlockState);
    }

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if(level != null && !level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public int getSlotLimit(int slot) {
            return 32; // Forces hoppers and players to stop at 32
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    // ---------------------------------------------------------
    // NEW: METHODS CALLED BY THE CAULDRON
    // ---------------------------------------------------------

    public boolean hasFuel() {
        // True if it's currently burning, OR if there is a valid fuel item waiting in the slot
        return this.internalBurnTime > 0 || ForgeHooks.getBurnTime(itemHandler.getStackInSlot(0), null) > 0;
    }
    public void consumeFuelTick() {
        if (this.internalBurnTime <= 0) {
            ItemStack fuelStack = itemHandler.getStackInSlot(0);
            int itemBurnTime = ForgeHooks.getBurnTime(fuelStack, null);

            if (itemBurnTime > 0) {
                this.internalBurnTime = itemBurnTime;
                fuelStack.shrink(1);

                setChanged();
                if(level != null && !level.isClientSide()) {
                    level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
                }
            }
        }

        if (this.internalBurnTime > 0) {
            this.internalBurnTime--; // Consume 1 tick of heat
            setChanged();
        }
    }

    public void drainFuel(int amount) {
        // 1. If we are out of heat, consume 1 fuel item to generate more
        if (this.internalBurnTime <= 0) {
            ItemStack fuelStack = itemHandler.getStackInSlot(0);
            int itemBurnTime = ForgeHooks.getBurnTime(fuelStack, null);

            if (itemBurnTime > 0) {
                this.internalBurnTime = itemBurnTime;
                fuelStack.shrink(1);

                // Force an update to the client (useful if you want to render fire particles while it has fuel)
                setChanged();
                if(level != null && !level.isClientSide()) {
                    level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
                }
            }
        }

        // 2. Drain the requested amount of heat
        if (this.internalBurnTime > 0) {
            this.internalBurnTime -= amount;
            setChanged();
        }
    }

    // ---------------------------------------------------------

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if(cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        // NEW: Save the burn time
        pTag.putInt("BurnTime", this.internalBurnTime);
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        // NEW: Load the burn time
        this.internalBurnTime = pTag.getInt("BurnTime");
    }

    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, FuelCrucibleEntity pBlockEntity) {
        if (pLevel.isClientSide()) {
            return;
        }
        // Note: The active draining is handled by the Cauldron, so we don't strictly
        // need anything in here unless you want the crucible to slowly burn out on its own over time.
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(getBlockPos()).inflate(2);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }
}