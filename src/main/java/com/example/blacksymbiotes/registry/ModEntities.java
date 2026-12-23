package com.example.blacksymbiotes.registry;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.entity.SymbioteEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(ForgeRegistries.ENTITIES, BlackSymbiotes.MODID);

    public static final RegistryObject<EntityType<SymbioteEntity>> SYMBIOTE = ENTITIES.register("symbiote",
        () -> EntityType.Builder.of(SymbioteEntity::new, MobCategory.MONSTER)
            .sized(0.75F, 0.55F).clientTrackingRange(8).updateInterval(2)
            .build(BlackSymbiotes.MODID + ":symbiote"));
}
