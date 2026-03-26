package net.samdwu.qitalisman.recipe;


import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class recipes {

    // 1. Create the DeferredRegisters
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, "qitalisman");

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, "qitalisman");

    // 2. Register the custom Recipe Type
    public static final RegistryObject<RecipeType<RefinementRecipe>> REFINEMENT_TYPE =
            RECIPE_TYPES.register("refinement", () -> RefinementRecipe.Type.INSTANCE);

    // 3. Register the custom Recipe Serializer
    public static final RegistryObject<RecipeSerializer<RefinementRecipe>> REFINEMENT_SERIALIZER =
            RECIPE_SERIALIZERS.register("refinement", () -> RefinementRecipe.Serializer.INSTANCE);

    // 4. Method to hook into the main mod event bus
    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}