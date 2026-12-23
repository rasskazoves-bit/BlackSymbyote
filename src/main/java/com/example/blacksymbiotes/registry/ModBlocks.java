package com.example.blacksymbiotes.registry;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.world.SymbioteNestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, BlackSymbiotes.MODID);

    public static final RegistryObject<Block> SYMBIOTE_NEST = BLOCKS.register("symbiote_nest",
        () -> new SymbioteNestBlock(BlockBehaviour.Properties.of(Material.CLAY).strength(1.2F).noOcclusion()));
}
