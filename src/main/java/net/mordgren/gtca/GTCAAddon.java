package net.mordgren.gtca;

import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.addon.events.KJSRecipeKeyEvent;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import net.mordgren.gtca.common.data.GTCAElements;
import net.mordgren.gtca.common.data.GTCAOres;
import net.mordgren.gtca.common.data.GTCARecipeInit;
import net.mordgren.gtca.common.data.GTCARecipeTypes;
import net.mordgren.gtca.common.data.GTCASounds;
import net.mordgren.gtca.common.registry.GTCARegistration;

/* GTCA_NEO_ONLY_START
import net.minecraft.data.recipes.RecipeOutput;
GTCA_NEO_ONLY_END */

//? if forge {
import net.minecraft.data.recipes.FinishedRecipe;

import java.util.function.Consumer;
//? }
@SuppressWarnings("unused")
//? if forge {
@com.gregtechceu.gtceu.api.addon.GTAddon
//? }
/* GTCA_NEO_ONLY_START
@com.gregtechceu.gtceu.api.addon.GTAddon(GTCA.MOD_ID)
GTCA_NEO_ONLY_END */
public class GTCAAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return GTCARegistration.REGISTRATE;
    }

    //? if forge {
    public void registerTagPrefixes() {
    }

    public void initializeAddon() {
        GTCA.LOGGER.info("GT Community Additions addon has loaded!");
    }

    public void registerElements() {
        GTCAElements.init();
    }

    public String addonModId() {
        return GTCA.MOD_ID;
    }

    public void addRecipes(Consumer<FinishedRecipe> provider) {
        GTCARecipeTypes.init();
        GTCARecipeInit.init(provider);
    }

    @Override
    public void registerRecipeKeys(KJSRecipeKeyEvent event) {
    }

    public void registerOreVeins() {
        GTCAOres.init();
    }

    public void registerSounds() {
        GTCASounds.init();
    }
    //? }

    /* GTCA_NEO_ONLY_START
    @Override
    public void gtInitComplete() {
        GTCA.LOGGER.info("GT Community Additions addon has loaded!");
        GTCAElements.init();
        GTCAOres.init();
        GTCASounds.init();
    }

    @Override
    public void addRecipes(RecipeOutput provider) {
        GTCARecipeTypes.init();
        GTCARecipeInit.init(provider);
    }

    @Override
    public void registerRecipeKeys(KJSRecipeKeyEvent event) {
    }
    GTCA_NEO_ONLY_END */
}
