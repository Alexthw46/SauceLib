package com.alexthw.sauce;

import com.alexthw.sauce.common.fluid.SourceFluid;
import com.alexthw.sauce.event.AttributeEventHandler;
import com.alexthw.sauce.event.DamageEventHandler;
import com.alexthw.sauce.event.GenericEventHandler;
import com.alexthw.sauce.network.SauceNet;
import com.alexthw.sauce.registry.ModRegistry;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.lib.LibBlockNames;
import com.hollingsworth.arsnouveau.setup.registry.CreativeTabRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Objects;

import static com.alexthw.sauce.registry.ModRegistry.SOURCE_FLUID_TYPE;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Sauce.MODID)
public class Sauce {
    public static final String MODID = "sauce";

    private static final Logger LOGGER = LogManager.getLogger();

    public static boolean SHOW_LIQUID_SOURCE = !FMLEnvironment.production;
    public static boolean ENABLE_ENTHRALL = !FMLEnvironment.production;
    public static boolean ENABLE_SPELL_CRIT = !FMLEnvironment.production;

    public Sauce(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistry.registerRegistries(modEventBus);
        ArsNouveauRegistry.init();
        modEventBus.addListener(this::setup);
        modEventBus.addListener(this::doClientStuff);
        modEventBus.addListener(this::registerClientExtensions);
        modEventBus.addListener(this::addToTab);
        modEventBus.addListener(this::registerCapabilities);
        modContainer.registerConfig(ModConfig.Type.SERVER, SauceConfig.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, SauceConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.STARTUP, SauceConfig.STARTUP_SPEC);
        modEventBus.addListener(SauceNet::register);
        NeoForge.EVENT_BUS.addListener(SauceNet::playerLogin);
        NeoForge.EVENT_BUS.register(DamageEventHandler.class);
        NeoForge.EVENT_BUS.register(AttributeEventHandler.class);
        NeoForge.EVENT_BUS.register(GenericEventHandler.class);
        if (FMLEnvironment.dist.isClient()) {
            new SourceFluid.FluidTypeSourceClient(modEventBus);
        }
    }

    public static ResourceLocation prefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    private void doClientStuff(final FMLClientSetupEvent event) {

    }

    public void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(SourceFluid.extension, ModRegistry.SOURCE_FLUID_TYPE);
    }

    private void setup(final FMLCommonSetupEvent ignoredEvent) {
        ArsNouveauRegistry.postInit();
        try {
            FluidInteractionRegistry.addInteraction(SOURCE_FLUID_TYPE.get(),
                    new FluidInteractionRegistry.InteractionInformation(
                            (level, currentPos, relativePos, currentState) ->
                                    level.getFluidState(relativePos).getFluidType() == NeoForgeMod.LAVA_TYPE.value() && level.getBlockState(currentPos.below()).is(Blocks.BLUE_ICE),
                            Objects.requireNonNull(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(ArsNouveau.MODID, LibBlockNames.SMOOTH_SOURCESTONE))).defaultBlockState()));
            FluidInteractionRegistry.addInteraction(SOURCE_FLUID_TYPE.get(),
                    new FluidInteractionRegistry.InteractionInformation(
                            (level, currentPos, relativePos, currentState) ->
                                    level.getFluidState(relativePos).getFluidType() == NeoForgeMod.LAVA_TYPE.value(),
                            Objects.requireNonNull(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(ArsNouveau.MODID, LibBlockNames.SOURCESTONE))).defaultBlockState()));
        } catch (NullPointerException npe) {
            System.out.println("Sourcestone not found, skipping interaction.");
        }
    }

    public void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() != CreativeTabRegistry.BLOCKS.get()) return;
        if (SHOW_LIQUID_SOURCE) {
            event.accept(ModRegistry.SOURCE_FLUID_BUCKET.get());
        }
        if (SauceConfig.Server.ENABLE_BIG_JARS.get()) {
            event.accept(ModRegistry.SOURCE_JAR_FRAME.get());
            event.accept(ModRegistry.SOURCE_JAR_VALVE.get());
            event.accept(ModRegistry.SOURCE_JAR_CORE.get());
        }
        event.accept(ModRegistry.ANIMA_ESSENCE.get());
        event.accept(ModRegistry.ARCANE_PLINTH.get());
        event.accept(ModRegistry.FRIEND_BOOK.get());
        event.accept(ModRegistry.GRAND_EXPERIENCE_GEM.get());
        event.accept(ModRegistry.SUPREME_EXPERIENCE_GEM.get());
    }

    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModRegistry.ARCANE_PLINTH_TILE.get(), (c, side) -> new InvWrapper(c));
    }
}
