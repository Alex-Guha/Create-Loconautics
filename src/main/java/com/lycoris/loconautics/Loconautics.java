package com.lycoris.loconautics;

import com.lycoris.loconautics.common.ConnectorDetachers;
import com.lycoris.loconautics.common.creative.BuildingTab;
import com.lycoris.loconautics.common.experimental.ExperimentalCondition;
import com.lycoris.loconautics.common.generated.ColorVariantPack;
import com.lycoris.loconautics.common.railway.PointOverrides;
import com.lycoris.loconautics.common.railway.SignalOverrides;
import com.lycoris.loconautics.common.sable.StationTrackRebind;
import com.lycoris.loconautics.common.strand.RemovedSubLevels;
import com.lycoris.loconautics.common.strand.RopeManager;
import com.lycoris.loconautics.common.strand.StrandKind;
import com.lycoris.loconautics.common.strand.StrandRemap;
import com.lycoris.loconautics.common.strand.StrandTrackingSystem;
import com.lycoris.loconautics.common.train.TrainStatusChat;
import com.lycoris.loconautics.common.turntable.TurntableRegistry;
import com.lycoris.loconautics.compat.Mods;
import com.lycoris.loconautics.compat.railways.RailwaysGauges;
import com.lycoris.loconautics.compat.cbc.CbcRecoilHandler;
import com.lycoris.loconautics.compat.computercraft.LoconauticsCCPlugin;
import com.lycoris.loconautics.compat.create.CreateStickerExtension;
import com.lycoris.loconautics.compat.create.ManeuverEditorInstruction;
import com.lycoris.loconautics.compat.create.patch.PloughWorldActor;
import com.lycoris.loconautics.compat.create.patch.RollerWorldActor;
import com.lycoris.loconautics.compat.simulated.SpringTwistLinks;
import com.lycoris.loconautics.config.ExperimentalConfig;
import com.lycoris.loconautics.config.LoconauticsConfig;
import com.lycoris.loconautics.content.bearingaxle.BogeyShaftPlacement;
import com.lycoris.loconautics.content.block.boltedcasing.BoltedCasings;
import com.lycoris.loconautics.content.boiler.BoilerBlocks;
import com.lycoris.loconautics.content.boiler.BoilerBodyInlet;
import com.lycoris.loconautics.content.boiler.BoilerContributions;
import com.lycoris.loconautics.content.boiler.BoilerTags;
import com.lycoris.loconautics.content.boiler.FuelGrades;
import com.lycoris.loconautics.content.boiler.bogey.BogeyPieces;
import com.lycoris.loconautics.compat.offroad.OffroadTires;
import com.lycoris.loconautics.compat.iprevamped.ImmersivePortalsCrossing;
import com.lycoris.loconautics.content.boiler.bogey.BoilerBogeyStyles;
import com.lycoris.loconautics.content.boiler.slant.SlantPlacement;
import com.lycoris.loconautics.content.buffer.BufferBlocks;
import com.lycoris.loconautics.content.buffer.BufferContactManager;
import com.lycoris.loconautics.content.cerisene.CeriseneBlocks;
import com.lycoris.loconautics.content.combustion.CombustionFuelLoader;
import com.lycoris.loconautics.content.combustion.SmallEngineBlocks;
import com.lycoris.loconautics.content.conductorshat.ConductorsGoggles;
import com.lycoris.loconautics.content.conductorshat.ConductorsHats;
import com.lycoris.loconautics.content.controls.panel.PanelDriveBus;
import com.lycoris.loconautics.content.controls.panel.target.PanelSignals;
import com.lycoris.loconautics.content.controls.panel.target.RedstoneTargets;
import com.lycoris.loconautics.content.dashboard.DashboardBlocks;
import com.lycoris.loconautics.content.headlight.HeadlightBlocks;
import com.lycoris.loconautics.content.hatch.NozzleSockets;
import com.lycoris.loconautics.content.hose.HoseStrandRemap;
import com.lycoris.loconautics.content.hose.rope.HoseRopeManager;
import com.lycoris.loconautics.content.hose.spray.HoseSprayLoader;
import com.lycoris.loconautics.content.hose.spray.entity.HoseSprayEntities;
import com.lycoris.loconautics.content.hose.spray.interaction.HoseSprayInteractions;
import com.lycoris.loconautics.content.hose.spray.interaction.VanillaHoseSprayInteractions;
import com.lycoris.loconautics.content.industrial.IndustrialBlocks;
import com.lycoris.loconautics.content.knuckle.KnuckleBlockEntity;
import com.lycoris.loconautics.content.knuckle.KnuckleConnectionManager;
import com.lycoris.loconautics.content.knuckle.KnuckleDetacher;
import com.lycoris.loconautics.content.knuckle.KnuckleJoint;
import com.lycoris.loconautics.content.locomotiveready.LocomotiveReadyWorld;
import com.lycoris.loconautics.content.schedule.SableScheduleRuntime;
import com.lycoris.loconautics.content.schedule.map.ChunkColorSamplerHandler;
import com.lycoris.loconautics.content.schedule.map.MapColorStorage;
import com.lycoris.loconautics.content.screwlink.ScrewLinkStrandRemap;
import com.lycoris.loconautics.content.screwlink.rope.ScrewLinkRopeManager;
import com.lycoris.loconautics.content.smokestack.SmokestackPlacement;
import com.lycoris.loconautics.content.steelcable.SteelCableStrandRemap;
import com.lycoris.loconautics.content.steelcable.rope.SteelCableRope;
import com.lycoris.loconautics.content.steelcable.rope.SteelCableRopeManager;
import com.lycoris.loconautics.content.turntablebearing.TurntableCogPlacement;
import com.lycoris.loconautics.content.variantpicker.data.VariantFamilyLoader;
import com.lycoris.loconautics.foundation.LoconauticsStress;
import com.lycoris.loconautics.foundation.debug.DebugLogFilter;
import com.lycoris.loconautics.network.packets.attachment.HoseSprayColorSyncPacket;
import com.lycoris.loconautics.network.packets.boiler.BoilerContributionsSyncPacket;
import com.lycoris.loconautics.network.packets.variantpicker.VariantFamilySyncPacket;
import com.lycoris.loconautics.registry.LoconauticsRegistries;
import com.lycoris.loconautics.registry.LoconauticsSounds;
import com.lycoris.loconautics.trainphysics.TrainConsist;
import com.lycoris.loconautics.trainphysics.coupling.BlockEntityCouplingProvider;
import com.lycoris.loconautics.trainphysics.coupling.CouplerTwist;
import com.lycoris.loconautics.trainphysics.coupling.RopeCouplingProvider;
import com.lycoris.loconautics.trainphysics.coupling.ScrewLinkCouplingProvider;
import com.lycoris.loconautics.trainphysics.coupling.SteelCableCouplingProvider;
import com.lycoris.loconautics.trainphysics.debug.RailDebug;
import com.lycoris.loconautics.trainphysics.debug.force.ForceTrace;
import com.lycoris.loconautics.trainphysics.drive.CarriageCollisions;
import com.lycoris.loconautics.trainphysics.drive.ExternalForceDerail;
import com.lycoris.loconautics.trainphysics.drive.SableTrainDriver;
import com.lycoris.loconautics.trainphysics.drive.SeatBlend;
import com.lycoris.loconautics.trainphysics.drive.TrainDerailment;
import com.lycoris.loconautics.trainphysics.glue.CarriageRoll;
import com.lycoris.loconautics.trainphysics.glue.RailGlue;
import com.lycoris.loconautics.trainphysics.glue.RailSnap;
import com.lycoris.loconautics.trainphysics.glue.WheelSupports;
import com.lycoris.loconautics.trainphysics.portal.TrainPortalCrossing;
import com.lycoris.loconautics.trainphysics.spawn.RerailApproach;
import com.lycoris.loconautics.trainphysics.spawn.RerailBalance;
import com.lycoris.loconautics.trainphysics.spawn.SubLevelSplitWatcher;
import com.lycoris.loconautics.trainphysics.state.CartLifecycle;
import com.lycoris.loconautics.trainphysics.state.CreateTrainShadow;
import com.lycoris.loconautics.trainphysics.state.GhostCreateStep;
import com.lycoris.loconautics.trainphysics.state.StationChunkTickets;
import com.lycoris.loconautics.trainphysics.state.TrainResidency;
import com.lycoris.loconautics.trainphysics.state.TravelSignSeed;
import com.lycoris.loconautics.trainphysics.sublevel.SubLevelContacts;
import com.lycoris.loconautics.trainphysics.wheels.GhostWheelBodies;
import com.lycoris.loconautics.trainphysics.wheels.GhostWheelProfiles;
import com.simibubi.create.content.contraptions.chassis.StickerBlockEntity;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.platform.SableEventPlatform;
import dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorBlockEntity;
import dev.simulated_team.simulated.content.blocks.spring.SpringBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(LoconauticsConstants.MOD_ID)
public final class Loconautics {

    public Loconautics(IEventBus modEventBus, ModContainer modContainer) {
        DebugLogFilter.install();
        LoconauticsRegistries.register(modEventBus);
        ExperimentalCondition.register(modEventBus);
        BoilerBlocks.register(modEventBus);
        BoilerBogeyStyles.init();
        BogeyPieces.init();
        CeriseneBlocks.register(modEventBus);
        HoseSprayEntities.register(modEventBus);
        LocomotiveReadyWorld.register(modEventBus);
        IndustrialBlocks.init();
        BoltedCasings.init();
        BuildingTab.init();
        DashboardBlocks.init();
        HeadlightBlocks.init();
        BufferBlocks.init();
        NozzleSockets.init();
        SmallEngineBlocks.init();
        ConductorsHats.init();
        ConductorsGoggles.init();
        LoconauticsSounds.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(RedstoneTargets::register);
        modEventBus.addListener(FuelGrades::register);
        modEventBus.addListener(GhostWheelProfiles::register);
        if (Mods.OFFROAD.isLoaded()) modEventBus.addListener(OffroadTires::onDefaultComponents);
        modEventBus.addListener(this::onAddPackFinders);
        modEventBus.addListener(
                StationChunkTickets::register);

        modContainer.registerConfig(ModConfig.Type.SERVER, LoconauticsConfig.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, ExperimentalConfig.SPEC, "loconautics-experimental.toml");

        NeoForge.EVENT_BUS.addListener(this::onServerStopped);
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);
        NeoForge.EVENT_BUS.addListener(this::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(SlantPlacement::onUse);
        NeoForge.EVENT_BUS.register(new ChunkColorSamplerHandler());
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                LoconauticsRegistries.HOSE_WINCH_BE.get(),
                (be, side) -> side == null || side == be.fluidInputSide()
                        ? be.getHoseFluidHandler() : null);
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                LoconauticsRegistries.HOSE_CONNECTOR_BE.get(),
                (be, side) -> side == null || side == be.plateSide() ? be.getLinkHandler() : null);
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                BoilerBlocks.BARREL_PIPE_CONNECTOR_BE.get(),
                (be, side) -> be.getFluidHandler());
        for (Block block : BuiltInRegistries.BLOCK) {
            event.registerBlock(
                    Capabilities.FluidHandler.BLOCK,
                    (level, pos, state, be, side) -> state.is(BoilerTags.BOILER_BODY)
                            || state.is(BoilerTags.BOILER_FIREBOX)
                            ? new BoilerBodyInlet(level, pos) : null,
                    block);
        }
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                SmallEngineBlocks.ENGINE_BE.get(),
                (be, side) -> be.fluidHandler(side));
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BoilerBlocks.FIREBOX_STOCKER_BE.get(),
                (be, side) -> be.isPrimary() ? be.inputHandler() : null);
        if (Mods.COMPUTERCRAFT.isLoaded()) {
            LoconauticsCCPlugin.onRegisterCapabilities(event);
        }
    }

    private static void onSubLevelContainerReady(Level level,
                                                 SubLevelContainer container) {
        if (container instanceof ServerSubLevelContainer serverContainer) {
            serverContainer.trackingSystem().addTrackingPlugin(
                    new StrandTrackingSystem<>(
                            serverContainer.getLevel(),
                            SteelCableRope::kind,
                            SteelCableRopeManager::get));
            serverContainer.trackingSystem().addTrackingPlugin(
                    new StrandTrackingSystem<>(
                            serverContainer.getLevel(),
                            rope -> StrandKind.WINCH_HOSE,
                            HoseRopeManager::get));
            KnuckleConnectionManager.watch(serverContainer);
            BufferContactManager.watch(serverContainer);
            RemovedSubLevels.watch(serverContainer);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LoconauticsConstants.LOGGER.info("Loconautics common setup");
        BogeyShaftPlacement.init();
        SmokestackPlacement.init();
        LoconauticsStress.register();
        event.enqueueWork(ConductorsGoggles::registerWearing);
        if (Mods.COMPUTERCRAFT.isLoaded()) {
            LoconauticsCCPlugin.install();
        }
        if (Mods.RAILWAYS.isLoaded()) {
            event.enqueueWork(RailwaysGauges::mapStyles);
        }
        if (Mods.IMMERSIVE_PORTALS_REVAMPED.isLoaded()) {
            ImmersivePortalsCrossing.register();
        }
        ForceTrace.register();
        CartLifecycle.register(
                RailGlue.STORE,
                WheelSupports.STORE,
                CarriageRoll.STORE,
                RailSnap.STORE,
                SeatBlend.STORE,
                CouplerTwist.STORE,
                RerailApproach.STORE,
                RerailBalance.STORE,
                ExternalForceDerail.STORE,
                TrainDerailment.STORE,
                GhostWheelBodies.STORE,
                SubLevelSplitWatcher.IGNORED_STORE,
                new TravelSignSeed(),
                GhostCreateStep.STORE,
                TrainResidency.STORE,
                SableScheduleRuntime.REPLAN_ON_RESEAT,
                TrainPortalCrossing.STORE);
        StrandRemap.register(
                SteelCableStrandRemap.INSTANCE);
        StrandRemap.register(
                HoseStrandRemap.INSTANCE);
        StrandRemap.register(
                ScrewLinkStrandRemap.INSTANCE);
        event.enqueueWork(TurntableCogPlacement::register);
        event.enqueueWork(ManeuverEditorInstruction::register);
        SableTrainDriver.register();
        RopeManager.register(HoseRopeManager::get);
        RopeManager.register(
                SteelCableRopeManager::get);
        RopeManager.register(
                ScrewLinkRopeManager::get);
        SableEventPlatform.INSTANCE.onPhysicsTick(
                HoseRopeManager::onPhysicsTick);
        SableEventPlatform.INSTANCE.onPhysicsTick(
                SteelCableRopeManager::onPhysicsTick);
        SableEventPlatform.INSTANCE.onPhysicsTick(
                ScrewLinkRopeManager::onPhysicsTick);
        SableEventPlatform.INSTANCE.onPhysicsTick(
                RollerWorldActor::onPhysicsTick);
        SableEventPlatform.INSTANCE.onPhysicsTick(
                PloughWorldActor::onPhysicsTick);
        SableEventPlatform.INSTANCE.onSubLevelContainerReady(
                Loconautics::onSubLevelContainerReady);
        SubLevelSplitWatcher.registerSplitListener();
        HoseSprayInteractions.setBuiltin(VanillaHoseSprayInteractions::register);
        HoseSprayInteractions.rebuild(() -> {});
        TrainConsist.registerProvider(
                new RopeCouplingProvider());
        TrainConsist.registerProvider(
                new BlockEntityCouplingProvider<>(
                        SpringBlockEntity.class,
                        SpringBlockEntity::getPartnerSubLevelID,
                        spring -> true)
                        .twist(SpringTwistLinks::link));
        TrainConsist.registerProvider(
                new BlockEntityCouplingProvider<>(
                        KnuckleBlockEntity.class,
                        KnuckleBlockEntity::getPartnerSubLevelId,
                        KnuckleBlockEntity::isConnected)
                        .twist((own, knuckle) -> knuckle.twistLink(own)));
        TrainConsist.registerProvider(
                new BlockEntityCouplingProvider<>(
                        DockingConnectorBlockEntity.class,
                        connector -> connector.otherConnectorSubLevelId,
                        DockingConnectorBlockEntity::hasOtherConnector)
                        .welded(DockingConnectorBlockEntity::isLocked));
        TrainConsist.registerProvider(
                new BlockEntityCouplingProvider<>(
                        StickerBlockEntity.class,
                        sticker -> ((CreateStickerExtension) sticker)
                                .loconautics$getPartnerSubLevelId(),
                        sticker -> true)
                        .welded(sticker -> true));
        TrainConsist.registerProvider(
                new SteelCableCouplingProvider());
        TrainConsist.registerProvider(
                new ScrewLinkCouplingProvider());
        ConnectorDetachers.register(
                new KnuckleDetacher());

        if (Mods.CREATE_BIG_CANNONS.isLoaded()) {
            NeoForge.EVENT_BUS.addListener(
                    CbcRecoilHandler::onEntityJoinLevel);
        }
    }

    private void onServerStopped(ServerStoppedEvent event) {
        runStopHook("PanelDriveBus", PanelDriveBus::clear);
        runStopHook("PanelSignals", PanelSignals::clear);
        runStopHook("MapColorStorage", MapColorStorage::closeAll);
        runStopHook("ForceTrace", ForceTrace::reset);
        runStopHook("RailDebug", RailDebug::clearSelections);
        runStopHook("RerailApproach", RerailApproach::clearAll);
        runStopHook("TurntableRegistry", TurntableRegistry::clear);
        runStopHook("SignalOverrides", SignalOverrides::clear);
        runStopHook("PointOverrides", PointOverrides::clearAll);
        // every one of these holds a constraint handle or a body from a rapier scene that is about to go away
        runStopHook("GhostWheelBodies", GhostWheelBodies::clear);
        runStopHook("KnuckleJoint", KnuckleJoint::clear);
        runStopHook("SubLevelContacts",SubLevelContacts::clear);
        runStopHook("CarriageCollisions", CarriageCollisions::clear);
        runStopHook("CreateTrainShadow", CreateTrainShadow::clear);
        runStopHook("SableTrainDriver", SableTrainDriver::clearAll);
        runStopHook("TrainResidency", TrainResidency::clear);
        runStopHook("TrainStatusChat", TrainStatusChat::clear);
        runStopHook("StationTrackRebind", StationTrackRebind::clear);
        runStopHook("BufferContactManager", BufferContactManager::clear);
    }

    private void runStopHook(String name, Runnable hook) {
        try {
            hook.run();
        } catch (Throwable t) {
            LoconauticsConstants.LOGGER.error("[shutdown] {} failed to clear, its static state may leak into the next server", name, t);
        }
    }

    private void onAddPackFinders(AddPackFindersEvent event) {
        PackType type = event.getPackType();
        event.addRepositorySource(accept -> accept.accept(
                ColorVariantPack.create(type)));
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new HoseSprayLoader());
        event.addListener(new BoilerContributions());
        event.addListener(new CombustionFuelLoader());
        event.addListener(new VariantFamilyLoader());
    }

    private void onDatapackSync(OnDatapackSyncEvent event) {
        var sprayColors = new HoseSprayColorSyncPacket(
                HoseSprayLoader.loadedColors());
        var families = new VariantFamilySyncPacket(
                VariantFamilyLoader.loaded());
        var boilerStats = new BoilerContributionsSyncPacket(
                BoilerContributions.snapshot());
        if (event.getPlayer() != null) {
            PacketDistributor.sendToPlayer(event.getPlayer(), sprayColors);
            PacketDistributor.sendToPlayer(event.getPlayer(), families);
            PacketDistributor.sendToPlayer(event.getPlayer(), boilerStats);
        } else {
            PacketDistributor.sendToAllPlayers(sprayColors);
            PacketDistributor.sendToAllPlayers(families);
            PacketDistributor.sendToAllPlayers(boilerStats);
        }
    }
}