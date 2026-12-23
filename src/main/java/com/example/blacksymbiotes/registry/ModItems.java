package com.example.blacksymbiotes.registry;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.item.SymbioteAbilityItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, BlackSymbiotes.MODID);

    public static final RegistryObject<Item> SYMBIOTE_NEST_ITEM = ITEMS.register("symbiote_nest",
        () -> new BlockItem(ModBlocks.SYMBIOTE_NEST.get(),
            new Item.Properties().tab(CreativeModeTab.TAB_DECORATIONS)));

    public static final RegistryObject<Item> SYMBIOTE_CLAW = ITEMS.register("symbiote_claw",
        () -> new SymbioteAbilityItem(new Item.Properties().tab(CreativeModeTab.TAB_COMBAT)
            .stacksTo(1).fireResistant()));
}
