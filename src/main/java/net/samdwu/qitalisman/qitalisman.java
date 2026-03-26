package net.samdwu.qitalisman;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.samdwu.qitalisman.blocks.blocks;
import net.samdwu.qitalisman.blocks.entity.blockentities;
import net.samdwu.qitalisman.client.renderer.FuelCrucibleRenderer;
import net.samdwu.qitalisman.client.renderer.QiCondenserRenderer;
import net.samdwu.qitalisman.client.renderer.RefinementCauldronRenderer;
import net.samdwu.qitalisman.items.items;
import net.samdwu.qitalisman.recipe.recipes;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(qitalisman.MODID)
public class qitalisman
{
    // Define mod id in a common place for everything to reference
    public static final String MODID = "qitalisman";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();
    public qitalisman(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);

        items.register(modEventBus);
        blocks.register(modEventBus);
        blockentities.register(modEventBus);
        recipes.register(modEventBus);


    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if(event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(blocks.REFINEMENT_CAULDRON);
            event.accept(blocks.FUEL_CRUCIBLE);
            event.accept(blocks.QI_CONDENSER);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {

            event.registerBlockEntityRenderer(blockentities.REFINEMENT_CAULDRON_BE.get(), RefinementCauldronRenderer::new);
            event.registerBlockEntityRenderer(blockentities.FUEL_CRUCIBLE_BE.get(), FuelCrucibleRenderer::new);
            event.registerBlockEntityRenderer(blockentities.QI_CONDENSER_BE.get(), QiCondenserRenderer::new);
        }
    }
}
