package pepjebs.complete_bone_meal.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import pepjebs.complete_bone_meal.CompleteBoneMealMod;

@Mixin(SugarCaneBlock.class)
@Implements(@Interface(iface = BonemealableBlock.class, prefix = "bonemealable$"))
public class SugarCaneBlockMixin {

    public boolean bonemealable$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return CompleteBoneMealMod.CONFIG == null || CompleteBoneMealMod.CONFIG.enableSugarCaneBoneMeal;
    }

    public boolean bonemealable$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos top = getTopMostPlant(level, pos);
        return level.getBlockState(top.above()).isAir() && level.getBlockState(top.above(2)).isAir();
    }

    public void bonemealable$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        BlockPos top = getTopMostPlant(level, pos);
        for (int i = 1; i < 3; i++) {
            level.setBlockAndUpdate(top.above(i), Blocks.SUGAR_CANE.defaultBlockState());
        }
    }

    @Unique
    private static BlockPos getTopMostPlant(BlockGetter level, BlockPos pos) {
        BlockPos current = pos;
        while (level.getBlockState(current.above()).getBlock() instanceof SugarCaneBlock) {
            current = current.above();
        }
        return current;
    }
}
