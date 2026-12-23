package com.example.blacksymbiotes.world;

import com.example.blacksymbiotes.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SymbioteNestBlock extends Block {
    public SymbioteNestBlock(Properties properties) { super(properties); }

    @Override
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide && level instanceof ServerLevel server) {
            var symbiote = ModEntities.SYMBIOTE.get().create(server);
            if (symbiote != null) {
                symbiote.moveTo(pos.getX() + 0.5, pos.getY() + 0.15, pos.getZ() + 0.5, player.getYRot(), 0);
                server.addFreshEntity(symbiote);
            }
            level.destroyBlock(pos, false);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        return InteractionResult.PASS;
    }
}
