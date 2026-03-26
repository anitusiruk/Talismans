package net.samdwu.qitalisman.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.samdwu.qitalisman.recipe.RefinementRecipe;

import java.util.ArrayList;
import java.util.List;

public class RefinementCauldronEntity extends BlockEntity {

    public enum RefinementState {
        IDLE, READY, CRAFTING
    }

    private RefinementState state = RefinementState.IDLE;
    private int progress = 0;
    private int maxProgress = 200;
    private int tickMessageCounter = 0;
    private final List<BlockPos> activeCrucibles = new ArrayList<>();

    // Tracks the active recipe
    private RefinementRecipe currentRecipe;

    public RefinementCauldronEntity(BlockPos pPos, BlockState pBlockState) {
        // Ensure blockentities.REFINEMENT_CAULDRON_BE.get() is your valid registry object
        super(blockentities.REFINEMENT_CAULDRON_BE.get(), pPos, pBlockState);
    }

    private final ItemStackHandler itemHandler = new ItemStackHandler(8) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if(level != null && !level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }
    };

    private final FluidTank fluidTank = new FluidTank(4000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if(level != null && !level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }
    };

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();
    private LazyOptional<IFluidHandler> lazyFluidHandler = LazyOptional.empty();

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if(cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
        if(cap == ForgeCapabilities.FLUID_HANDLER) {
            return lazyFluidHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
        lazyFluidHandler = LazyOptional.of(() -> fluidTank);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
        lazyFluidHandler.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        fluidTank.writeToNBT(pTag);

        pTag.putInt("RefinementState", this.state.ordinal());
        pTag.putInt("CraftingProgress", this.progress);

        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        fluidTank.readFromNBT(pTag);

        if (pTag.contains("RefinementState")) {
            this.state = RefinementState.values()[pTag.getInt("RefinementState")];
        }
        this.progress = pTag.getInt("CraftingProgress");
    }

    public void drops() {
        if (this.level == null) return;
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    public FluidTank getFluidTank() { return fluidTank; }
    public ItemStackHandler getItemHandler() { return itemHandler; }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    public static void tick(Level pLevel, BlockPos pPos, BlockState pState, RefinementCauldronEntity pEntity) {
        if (pLevel.isClientSide()) return;

        switch (pEntity.state) {
            case IDLE:
                if (pEntity.tickMessageCounter++ % 20 == 0) {
                    pEntity.checkMultiblockAndRecipe(pLevel, pPos);
                }
                break;

            case READY:
                // FIX: Actually tell the cauldron to start crafting!
                if (pEntity.isMultiblockValid(pLevel, pPos)) {
                    pEntity.attemptStartCrafting();
                } else {
                    pEntity.state = RefinementState.IDLE;
                    pEntity.currentRecipe = null;
                    pEntity.setChanged();
                }
                break;

            case CRAFTING:
                pEntity.processCrafting(pLevel, pPos);
                break;
        }
    }

    private void checkMultiblockAndRecipe(Level level, BlockPos pos) {
        // 1. Check Water Requirement (Must be Water, Must be >= 1000mB)
        net.minecraftforge.fluids.FluidStack currentFluid = fluidTank.getFluid();
        if (currentFluid.isEmpty() || currentFluid.getFluid() != net.minecraft.world.level.material.Fluids.WATER || currentFluid.getAmount() < 1000) {
            if (tickMessageCounter % 100 == 0) {
                broadcastCraftingMessage(level, pos, "Error: Cauldron requires at least 1 Bucket (1000mB) of Water!");
            }
            return;
        }

        // 2. Check Crucibles
        activeCrucibles.clear();
        BlockPos[] possibleCrucibles = {
                pos.offset(2, 0, 2), pos.offset(-2, 0, 2),
                pos.offset(2, 0, -2), pos.offset(-2, 0, -2)
        };

        for (BlockPos p : possibleCrucibles) {
            BlockEntity be = level.getBlockEntity(p);
            // Assuming your FuelCrucibleEntity has a hasFuel() method
            if (be instanceof FuelCrucibleEntity crucible && crucible.hasFuel()) {
                activeCrucibles.add(p);
            }
        }

        if (activeCrucibles.isEmpty()){
            if (tickMessageCounter % 100 == 0)
                broadcastCraftingMessage(level, pos, "Error: Waiting for fueled Crucibles at (±2, 0, ±2)...");
            return;
        }

        // 3. Check Recipe
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        boolean hasItems = false;
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            ItemStack stack = itemHandler.getStackInSlot(i);
            inventory.setItem(i, stack);
            if (!stack.isEmpty()) hasItems = true;
        }

        if (!hasItems) return;

        var match = level.getRecipeManager().getRecipeFor(RefinementRecipe.Type.INSTANCE, inventory, level);

        if (match.isPresent()) {
            this.currentRecipe = match.get();

            // 4. Check Qi Condenser (Now using the recipe's actual Qi Cost)
            BlockEntity qiBE = level.getBlockEntity(pos.above(2));
            int requiredQi = this.currentRecipe.getQiCost();

            if (!(qiBE instanceof QiCondenserEntity condenser) || !condenser.hasEnoughQi(requiredQi)) {
                if (tickMessageCounter % 100 == 0) {
                    broadcastCraftingMessage(level, pos, "Error: Condenser needs " + requiredQi + " Qi!");
                }
                this.currentRecipe = null;
                return;
            }

            this.state = RefinementState.READY;
            broadcastCraftingMessage(level, pos, "Recipe Found! Starting craft...");
            setChanged();
        } else {
            this.currentRecipe = null;
            this.state = RefinementState.IDLE;
            if (tickMessageCounter % 100 == 0) {
                broadcastCraftingMessage(level, pos, "Error: Items detected, but no JSON recipe matches.");
            }
            setChanged();
        }
    }

    private boolean isMultiblockValid(Level level, BlockPos pos) {
        // Re-check the Condenser
        BlockEntity qiBE = level.getBlockEntity(pos.above(2));
        if (!(qiBE instanceof QiCondenserEntity condenser) || !condenser.hasEnoughQi(this.currentRecipe.getQiCost())) {
            return false;
        }

        // Re-check the Crucibles
        int burningCrucibles = 0;
        for (BlockPos p : activeCrucibles) {
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof FuelCrucibleEntity crucible && crucible.hasFuel()) {
                burningCrucibles++;
            }
        }

        // If all of the crucibles we started with ran out of fuel or were broken, fail the craft.
        return burningCrucibles == activeCrucibles.size();
    }

    public boolean attemptStartCrafting() {
        // If we aren't ready, or missing the level/recipe, fail immediately
        if (this.state != RefinementState.READY || this.level == null || this.currentRecipe == null) {
            return false;
        }

        // Direct transition: No item requirement
        this.state = RefinementState.CRAFTING;
        this.progress = 0;

        // Mark for saving
        setChanged();
        return true;
    }

    private void processCrafting(Level level, BlockPos pos) {
        int speed = activeCrucibles.size();

        if (speed == 0 || !isMultiblockValid(level, pos)) {
            this.state = RefinementState.IDLE;
            this.progress = 0;
            this.currentRecipe = null;
            setChanged();
            return;
        }

        // --- NEW: Tell the crucibles to burn their fuel ---
        for (BlockPos p : activeCrucibles) {
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof FuelCrucibleEntity crucible) {
                // IMPORTANT: You need to make sure this method exists in FuelCrucibleEntity!
                // It should decrease fuel ticks or consume an item.
                crucible.consumeFuelTick();
            }
        }

        this.progress += speed;
        this.tickMessageCounter++;
        setChanged();

        if (tickMessageCounter % 60 == 0) {
            broadcastCraftingMessage(level, pos, "The refinement process destabilizes the air...");
        }

        if (progress >= maxProgress) {
            finishCrafting(level, pos);
        }
    }

    private void finishCrafting(Level level, BlockPos pos) {
        if (this.currentRecipe == null) return;

        // 1. Extract exactly 1 item from every slot that contains an item
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            if (!itemHandler.getStackInSlot(i).isEmpty()) {
                itemHandler.extractItem(i, 1, false);
            }
        }

        // 2. Drain exactly 1 Bucket (1000mB) of Water
        fluidTank.drain(1000, IFluidHandler.FluidAction.EXECUTE);

        // 3. Drain the exact Qi Cost from the Condenser
        BlockEntity qiBE = level.getBlockEntity(pos.above(2));
        if (qiBE instanceof QiCondenserEntity condenser) {
            // IMPORTANT: You need to make sure drainQi() exists in QiCondenserEntity!
            condenser.drainQi(this.currentRecipe.getQiCost());
        }

        // 4. Drop Output directly in the world above the cauldron
        ItemStack result = this.currentRecipe.getResultItem(level.registryAccess());
        Containers.dropItemStack(level, pos.getX(), pos.getY() + 1.0, pos.getZ(), result);

        broadcastCraftingMessage(level, pos, "Refinement Complete!");

        this.progress = 0;
        this.currentRecipe = null;
        this.state = RefinementState.IDLE;
        setChanged();
    }

    private void broadcastCraftingMessage(Level level, BlockPos pos, String message) {
        AABB bounds = new AABB(pos).inflate(10);
        List<Player> players = level.getEntitiesOfClass(Player.class, bounds);
        for (Player player : players) {
            player.sendSystemMessage(Component.literal(message));
        }
    }
}