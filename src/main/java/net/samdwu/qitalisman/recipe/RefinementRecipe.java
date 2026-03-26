package net.samdwu.qitalisman.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class RefinementRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final ItemStack output;
    private final NonNullList<Ingredient> recipeItems;
    private final int qiCost; // Example custom parameter

    public RefinementRecipe(ResourceLocation id, ItemStack output, NonNullList<Ingredient> recipeItems, int qiCost) {
        this.id = id;
        this.output = output;
        this.recipeItems = recipeItems;
        this.qiCost = qiCost;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if(pLevel.isClientSide()) return false;

        java.util.List<ItemStack> inputs = new java.util.ArrayList<>();
        for (int i = 0; i < pContainer.getContainerSize(); i++) {
            ItemStack stack = pContainer.getItem(i);
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }

        // If the cauldron doesn't have the exact number of items the recipe needs, fail early
        if (inputs.size() != this.recipeItems.size()) {
            return false;
        }

        // Check if every item in the cauldron matches an ingredient in the recipe
        java.util.List<Ingredient> ingredients = new java.util.ArrayList<>(this.recipeItems);
        for (ItemStack input : inputs) {
            boolean matched = false;
            for (int i = 0; i < ingredients.size(); i++) {
                if (ingredients.get(i).test(input)) {
                    ingredients.remove(i);
                    matched = true;
                    break; // Move to the next input item
                }
            }
            if (!matched) return false;
        }

        // If we cleared all ingredients, it's a perfect match
        return ingredients.isEmpty();
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return output.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public int getQiCost() {
        return qiCost;
    }

    public static class Type implements RecipeType<RefinementRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "refinement";
    }

    public static class Serializer implements RecipeSerializer<RefinementRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = new ResourceLocation("qitalisman", "refinement");

        @Override
        public RefinementRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(pSerializedRecipe, "output"));
            JsonArray ingredients = GsonHelper.getAsJsonArray(pSerializedRecipe, "ingredients");

            // Read exactly however many ingredients are in the JSON
            NonNullList<Ingredient> inputs = NonNullList.withSize(ingredients.size(), Ingredient.EMPTY);
            for (int i = 0; i < ingredients.size(); i++) {
                inputs.set(i, Ingredient.fromJson(ingredients.get(i)));
            }

            int qiCost = GsonHelper.getAsInt(pSerializedRecipe, "qi_cost", 100);

            return new RefinementRecipe(pRecipeId, output, inputs, qiCost);
        }

        @Override
        public @Nullable RefinementRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            // Dynamically read the size from the buffer
            int size = pBuffer.readInt();
            NonNullList<Ingredient> inputs = NonNullList.withSize(size, Ingredient.EMPTY);
            for (int i = 0; i < size; i++) {
                inputs.set(i, Ingredient.fromNetwork(pBuffer));
            }
            ItemStack output = pBuffer.readItem();
            int qiCost = pBuffer.readInt();
            return new RefinementRecipe(pRecipeId, output, inputs, qiCost);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, RefinementRecipe pRecipe) {
            pBuffer.writeInt(pRecipe.recipeItems.size());
            for (Ingredient ing : pRecipe.recipeItems) {
                ing.toNetwork(pBuffer);
            }
            pBuffer.writeItemStack(pRecipe.getResultItem(null), false);
            pBuffer.writeInt(pRecipe.qiCost);
        }
    }
}