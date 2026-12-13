package com.lycoris.loconautics.content.boiler.bogey;

import com.lycoris.loconautics.common.LinkHolder;
import com.lycoris.loconautics.common.RedstoneLinkPair;
import com.lycoris.loconautics.common.track.Gauge;
import com.lycoris.loconautics.compat.Mods;
import com.lycoris.loconautics.config.LoconauticsConfig;
import com.lycoris.loconautics.content.boiler.BoilerLookup;
import com.lycoris.loconautics.content.boiler.BoilerTags;
import com.lycoris.loconautics.content.boiler.firebox.FireboxBlockEntity;
import com.lycoris.loconautics.foundation.LoconauticsLang;
import com.lycoris.loconautics.registry.LoconauticsRegistries;
import com.lycoris.loconautics.trainphysics.drive.AxleGearing;
import com.lycoris.loconautics.trainphysics.drive.AxleImpact;
import com.lycoris.loconautics.trainphysics.drive.TrainDriveSource;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlock;
import com.simibubi.create.content.trains.bogey.AbstractBogeyBlockEntity;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BoilerBogeyBlockEntity extends AbstractBogeyBlockEntity implements MenuProvider, LinkHolder, TrainDriveSource,
        IHaveGoggleInformation {

    private final RedstoneLinkPair throttleLinks = new RedstoneLinkPair(this,
            this::setSpeedPower, s -> setReversed(s > 0));
    private final RedstoneLinkPair steerLinks = new RedstoneLinkPair(this,
            s -> setLeft(s > 0), s -> setRight(s > 0));

    private int speedPower;
    private boolean reversed;
    private boolean left;
    private boolean right;

    private static final long LOOKUP_TICKS = 20L;

    private long placedTime;
    private double slopeAngleDeg;
    private double massShare;
    private boolean opposed;
    private long lookedUp = -LOOKUP_TICKS;
    @Nullable private FireboxBlockEntity boiler;
    private final BoilerBogeySteam steam = new BoilerBogeySteam();

    public void clientTick() {
        steam.tick(level, worldPosition);
    }

    public BoilerBogeyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public BogeyStyle getDefaultStyle() {
        return BoilerBogeyStyles.BOILER;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level == null || level.isClientSide) return;
        if (placedTime == 0L) placedTime = level.getGameTime();
        registerLinks();
    }

    @Override
    public void setRemoved() {
        releaseLinks();
        FireboxBlockEntity fire = boiler;
        if (fire != null) fire.clearBogeyDemand(worldPosition);
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        releaseLinks();
    }

    @Override
    public void releaseLinks() {
        if (level == null) return;
        throttleLinks.unregister(level);
        steerLinks.unregister(level);
    }

    private void registerLinks() {
        throttleLinks.register(level);
        steerLinks.register(level);
    }

    public int speedPower() {
        return speedPower;
    }

    public boolean isReversed() {
        return reversed;
    }

    public int steerInput() {
        if (left == right) return 0;
        return left ? -1 : 1;
    }

    private void setSpeedPower(int power) {
        int clamped = Math.max(0, Math.min(15, power));
        if (speedPower == clamped) return;
        speedPower = clamped;
        setChanged();
    }

    private void setReversed(boolean active) {
        if (reversed == active) return;
        reversed = active;
        setChanged();
    }

    private void setLeft(boolean active) {
        if (left == active) return;
        left = active;
        setChanged();
    }

    private void setRight(boolean active) {
        if (right == active) return;
        right = active;
        setChanged();
    }

    public void setSpeedFrequency(ItemStack first, ItemStack second) {
        throttleLinks.setFirstFrequency(first, second);
        rebind(throttleLinks);
    }

    public void setDirectionFrequency(ItemStack first, ItemStack second) {
        throttleLinks.setSecondFrequency(first, second);
        rebind(throttleLinks);
    }

    public void setLeftFrequency(ItemStack first, ItemStack second) {
        steerLinks.setFirstFrequency(first, second);
        rebind(steerLinks);
    }

    public void setRightFrequency(ItemStack first, ItemStack second) {
        steerLinks.setSecondFrequency(first, second);
        rebind(steerLinks);
    }

    private void rebind(RedstoneLinkPair pair) {
        if (level != null && !level.isClientSide) pair.register(level);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Nullable
    public FireboxBlockEntity boiler() {
        if (level == null || level.isClientSide) return null;
        long now = level.getGameTime();
        if (boiler != null && boiler.isRemoved()) {
            boiler = null;
            lookedUp = -LOOKUP_TICKS;
        }
        if (now - lookedUp < LOOKUP_TICKS) return boiler;
        lookedUp = now;
        BlockPos above = worldPosition.above();
        boolean onBody = level.getBlockState(above).is(BoilerTags.BOILER_BODY)
                || level.getBlockState(above).is(BoilerTags.BOILER_FIREBOX);
        boiler = onBody ? BoilerLookup.controllerFor(level, above) : null;
        return boiler;
    }

    private float pressure() {
        FireboxBlockEntity fire = boiler();
        return fire == null ? 0f : fire.drivePressure();
    }

    @Override
    public double powerFraction() {
        if (!isComplete()) return 0.0;
        return pressure() * wheelFactor();
    }

    private double wheelFactor() {
        return 1.0 + LoconauticsConfig.WHEEL_PAIR_BONUS.get() * Math.max(0, wheelPairs() - 1);
    }

    @Override
    public double trainMass() {
        return massShare;
    }

    public int wheelPairs() {
        return BoilerBogeyWheels.read(getBogeyData());
    }

    public void flipPistons() {
        setPistonsRear(!getBogeyData().getBoolean(BoilerBogeyWheels.PISTONS_REAR_KEY));
    }

    public void setPistonsRear(boolean rear) {
        getBogeyData().putBoolean(BoilerBogeyWheels.PISTONS_REAR_KEY, rear);
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public boolean addWheelPair(String color) {
        int pairs = wheelPairs();
        if (pairs >= BoilerBogeyWheels.MAX_PAIRS || !hasChassis()
                || pairs > 0 && !color.equals(BoilerBogeyWheels.color(getBogeyData()))) return false;
        setWheels(pairs + 1, color);
        return true;
    }

    public boolean removeWheelPair() {
        int pairs = wheelPairs();
        if (pairs <= BoilerBogeyWheels.MIN_PAIRS || pairs == 1 && !BogeyPiece.wheelsHold(getBogeyData()).isEmpty()) {
            return false;
        }
        setWheels(pairs - 1, BoilerBogeyWheels.color(getBogeyData()));
        return true;
    }

    void setWheels(int pairs, String color) {
        getBogeyData().putInt(BoilerBogeyWheels.KEY, pairs);
        getBogeyData().putString(BoilerBogeyWheels.COLOR_KEY, color);
        synced();
    }

    public ItemStack wheelStack(int count) {
        return new ItemStack(BogeyPieces.item(null, BoilerBogeyWheels.color(getBogeyData())), count);
    }

    void setPiece(BogeyPiece piece, @Nullable String color, int count) {
        if (color == null || count <= 0) {
            piece.remove(getBogeyData());
        } else {
            piece.install(getBogeyData(), color);
            if (piece == BogeyPiece.CHASSIS) BogeyPiece.setChassisCount(getBogeyData(), count);
        }
        synced();
    }

    public boolean isComplete() {
        return BogeyPiece.complete(getBogeyData());
    }

    public boolean hasChassis() {
        return BogeyPiece.CHASSIS.installed(getBogeyData());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String step = nextStepKey();
        if (step == null) return false;
        LoconauticsLang.translate("gui.goggles.bogey_stats").forGoggles(tooltip);
        LoconauticsLang.translate(isComplete() ? "gui.goggles.bogey_unbound" : "gui.goggles.bogey_incomplete")
                .style(ChatFormatting.RED).forGoggles(tooltip);
        LoconauticsLang.translate("gui.goggles.boiler_next_step").style(ChatFormatting.GRAY).forGoggles(tooltip);
        LoconauticsLang.translate("gui.goggles.bogey_step_" + step).style(ChatFormatting.YELLOW).forGoggles(tooltip, 1);
        return true;
    }

    @Nullable
    public String nextStepKey() {
        CompoundTag data = getBogeyData();
        if (!hasChassis()) return BogeyPiece.CHASSIS.id();
        if (wheelPairs() == 0) return "wheels";
        for (BogeyPiece piece : new BogeyPiece[]{BogeyPiece.FRAME, BogeyPiece.PISTONS, BogeyPiece.VALVE}) {
            if (!piece.installed(data)) return piece.id();
        }
        if (wheelPairs() > 1 && !BogeyPiece.RODS.installed(data)) return BogeyPiece.RODS.id();
        return throttleLinks.isBound() && steerLinks.isBound() ? null : "frequencies";
    }

    public boolean installPiece(BogeyPiece piece, String color) {
        int count = piece.count(getBogeyData());
        if (count >= piece.limit() || count > 0 && !color.equals(piece.color(getBogeyData()))
                || !piece.canInstall(getBogeyData())) return false;
        setPiece(piece, color, count + 1);
        return true;
    }

    public ItemStack removePiece(BogeyPiece piece) {
        if (!piece.installed(getBogeyData()) || !piece.holds(getBogeyData()).isEmpty()) return ItemStack.EMPTY;
        ItemStack back = stackOf(piece);
        piece.remove(getBogeyData());
        synced();
        return back;
    }

    public ItemStack removeLastPiece() {
        int chassis = BogeyPiece.CHASSIS.count(getBogeyData());
        if (chassis > 1) {
            ItemStack one = stackOf(BogeyPiece.CHASSIS).copyWithCount(1);
            setPiece(BogeyPiece.CHASSIS, BogeyPiece.CHASSIS.color(getBogeyData()), chassis - 1);
            return one;
        }
        BogeyPiece[] all = BogeyPiece.values();
        for (int i = all.length - 1; i >= 0; i--) {
            ItemStack back = removePiece(all[i]);
            if (!back.isEmpty()) return back;
        }
        return ItemStack.EMPTY;
    }

    public void toolboxInsert(Player player, int inventorySlot) {
        Inventory inventory = player.getInventory();
        if (inventorySlot < 0 || inventorySlot >= inventory.items.size()) return;
        ItemStack stack = inventory.getItem(inventorySlot);
        inventory.setItem(inventorySlot, ItemHandlerHelper.insertItem(new BogeyPieceHandler(this), stack, false));
    }

    public void toolboxColor(int slot, int color) {
        BogeyPiece piece = BoilerBogeyMenu.SLOT_PIECES[slot];
        if (color < 0 || color >= BogeyPieces.COLORS.size()) return;
        if (piece == null) {
            if (wheelPairs() > 0) setWheels(wheelPairs(), BogeyPieces.COLORS.get(color));
        } else if (piece.installed(getBogeyData())) {
            piece.install(getBogeyData(), BogeyPieces.COLORS.get(color));
            synced();
        }
    }

    public void retrieveAll(Player player) {
        for (BogeyPiece piece : new BogeyPiece[]{BogeyPiece.RODS, BogeyPiece.VALVE, BogeyPiece.PISTONS, BogeyPiece.FRAME}) {
            ItemStack back = removePiece(piece);
            if (!back.isEmpty()) player.getInventory().placeItemBackInInventory(back);
        }
        int pairs = 0;
        while (removeWheelPair()) {
            pairs++;
        }
        if (pairs > 0) {
            player.getInventory().placeItemBackInInventory(wheelStack(pairs));
        }
        ItemStack chassis = removePiece(BogeyPiece.CHASSIS);
        if (!chassis.isEmpty()) player.getInventory().placeItemBackInInventory(chassis);
    }

    public void cycleGauge() {
        if (!Mods.RAILWAYS.isLoaded()) return;
        Gauge[] all = Gauge.values();
        int now = BoilerBogeyStyles.gaugeOf(getStyle()).ordinal();
        for (int step = 1; step <= all.length; step++) {
            BogeyStyle next = BoilerBogeyStyles.styleOf(all[(now + step) % all.length]);
            if (next != null) {
                setBogeyStyle(next);
                return;
            }
        }
    }

    public List<ItemStack> installedPieces() {
        List<ItemStack> out = new ArrayList<>();
        for (BogeyPiece piece : BogeyPiece.values()) {
            if (piece.installed(getBogeyData())) out.add(stackOf(piece));
        }
        return out;
    }

    private ItemStack stackOf(BogeyPiece piece) {
        return new ItemStack(BogeyPieces.item(piece, piece.color(getBogeyData())), piece.count(getBogeyData()));
    }

    private void synced() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public boolean isOpposed() {
        return opposed;
    }

    @Override
    public BlockPos driverBogeyPos() {
        return worldPosition;
    }

    @Override
    public Direction frontLocal() {
        // the pistons are the front
        Direction.Axis axis = getBlockState().getValue(AbstractBogeyBlock.AXIS);
        boolean rear = BoilerBogeyWheels.pistonsRear(getBogeyData());
        return Direction.get(rear ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE, axis);
    }

    @Override
    public double rawRpm() {
        double rpm = Math.round(Math.ceil(speedPower * AxleGearing.FULL_RPM / 15.0) * pressure() / 2.0) * 2.0;
        return reversed ? -rpm : rpm;
    }

    @Override
    public double effectiveRpm() {
        FireboxBlockEntity fire = boiler();
        if (!isComplete() || fire == null || !isPlumbed() || fire.pool().bogeysOverdrawn()) return 0.0;
        return rawRpm();
    }

    @Override
    public boolean isPlumbed() {
        return pressure() > 0f;
    }

    @Override
    public long getPlacedTime() {
        return placedTime;
    }

    @Override
    public int getSteerInput() {
        return steerInput();
    }

    @Override
    public int gear() {
        return 0;
    }

    @Override
    public double gearRatio() {
        return 1.0;
    }

    @Override
    public double maxGearRatio() {
        return 1.0;
    }

    @Override
    public AxleGearing.Load gearingLoad(double massShare, boolean opposed, boolean gearsEnabled) {
        return new AxleGearing.Load(null, 0.0, 0.0, 0.0, directImpact(massShare, opposed), 0);
    }

    @Override
    public double directImpact(double massShare, boolean opposed) {
        return AxleImpact.of(massShare, slopeAngleDeg, opposed);
    }

    @Override
    public void setConsistLoad(double massShare, boolean opposed, int group, double ownStrength,
                               double netStrength, double slipFactor, int groupSize,
                               AxleGearing.Gearing gearing) {
        this.massShare = massShare;
        this.opposed = opposed;
        FireboxBlockEntity fire = boiler();
        if (fire != null) {
            fire.reportBogeyDemand(worldPosition,
                    (float) (directImpact(massShare, opposed) * Math.abs(rawRpm()) * wheelFactor()));
        }
    }

    @Override
    public void setSlopeAngle(double degrees) {
        this.slopeAngleDeg = Math.max(0.0, degrees);
    }

    @Override
    public void resetGearing() {
    }

    public RedstoneLinkPair throttleLinks() {
        return throttleLinks;
    }

    public RedstoneLinkPair steerLinks() {
        return steerLinks;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.loconautics.boiler_bogey");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new BoilerBogeyMenu(LoconauticsRegistries.BOILER_BOGEY_MENU.get(), id, inventory, this);
    }

    public void sendToMenu(RegistryFriendlyByteBuf buffer, boolean toolbox) {
        buffer.writeBlockPos(worldPosition);
        buffer.writeNbt(saveWithoutMetadata(buffer.registryAccess()));
        buffer.writeBoolean(toolbox);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("SpeedPower", speedPower);
        tag.putBoolean("Reversed", reversed);
        tag.putBoolean("Left", left);
        tag.putBoolean("Right", right);
        tag.putLong("PlacedTime", placedTime);
        CompoundTag freq = new CompoundTag();
        freq.put("SpeedFirst", throttleLinks.getFirstFreqA().saveOptional(registries));
        freq.put("SpeedSecond", throttleLinks.getFirstFreqB().saveOptional(registries));
        freq.put("DirFirst", throttleLinks.getSecondFreqA().saveOptional(registries));
        freq.put("DirSecond", throttleLinks.getSecondFreqB().saveOptional(registries));
        freq.put("LeftFirst", steerLinks.getFirstFreqA().saveOptional(registries));
        freq.put("LeftSecond", steerLinks.getFirstFreqB().saveOptional(registries));
        freq.put("RightFirst", steerLinks.getSecondFreqA().saveOptional(registries));
        freq.put("RightSecond", steerLinks.getSecondFreqB().saveOptional(registries));
        tag.put("Frequency", freq);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        speedPower = tag.getInt("SpeedPower");
        reversed = tag.getBoolean("Reversed");
        left = tag.getBoolean("Left");
        right = tag.getBoolean("Right");
        placedTime = tag.getLong("PlacedTime");
        if (!tag.contains("Frequency")) return;
        CompoundTag freq = tag.getCompound("Frequency");
        throttleLinks.setFirstFrequency(
                ItemStack.parseOptional(registries, freq.getCompound("SpeedFirst")),
                ItemStack.parseOptional(registries, freq.getCompound("SpeedSecond")));
        throttleLinks.setSecondFrequency(
                ItemStack.parseOptional(registries, freq.getCompound("DirFirst")),
                ItemStack.parseOptional(registries, freq.getCompound("DirSecond")));
        steerLinks.setFirstFrequency(
                ItemStack.parseOptional(registries, freq.getCompound("LeftFirst")),
                ItemStack.parseOptional(registries, freq.getCompound("LeftSecond")));
        steerLinks.setSecondFrequency(
                ItemStack.parseOptional(registries, freq.getCompound("RightFirst")),
                ItemStack.parseOptional(registries, freq.getCompound("RightSecond")));
    }
}
