package net.samdwu.qitalisman.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.samdwu.qitalisman.recipe.recipes;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RefinementRecipeBuilder {
    private final Item result;
    private final int count;
    private final int qiCost;
    private final List<Ingredient> ingredients = new ArrayList<>();

    public RefinementRecipeBuilder(Item result, int count, int qiCost) {
        this.result = result;
        this.count = count;
        this.qiCost = qiCost;
    }

    public RefinementRecipeBuilder requires(Item item) {
        this.ingredients.add(Ingredient.of(item));
        return this;
    }

    public void save(Consumer<FinishedRecipe> pFinishedRecipeConsumer, String pId) {
        pFinishedRecipeConsumer.accept(new Result(new ResourceLocation("qitalisman", pId), this.result, this.count, this.ingredients, this.qiCost));
    }

    private static class Result implements FinishedRecipe {
        private final ResourceLocation id;
        private final Item result;
        private final int count;
        private final List<Ingredient> ingredients;
        private final int qiCost;

        public Result(ResourceLocation id, Item result, int count, List<Ingredient> ingredients, int qiCost) {
            this.id = id;
            this.result = result;
            this.count = count;
            this.ingredients = ingredients;
            this.qiCost = qiCost;
        }

        @Override
        public void serializeRecipeData(JsonObject pJson) {
            JsonArray jsonArray = new JsonArray();
            for (Ingredient ingredient : ingredients) {
                jsonArray.add(ingredient.toJson());
            }
            pJson.add("ingredients", jsonArray);

            JsonObject itemObj = new JsonObject();
            itemObj.addProperty("item", net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(result).toString());
            itemObj.addProperty("count", count);
            pJson.add("output", itemObj);

            pJson.addProperty("qi_cost", qiCost);
        }

        @Override
        public ResourceLocation getId() { return id; }

        @Override
        public RecipeSerializer<?> getType() { return recipes.REFINEMENT_SERIALIZER.get(); }

        @Nullable
        @Override
        public JsonObject serializeAdvancement() { return null; }

        @Nullable
        @Override
        public ResourceLocation getAdvancementId() { return null; }
    }
}