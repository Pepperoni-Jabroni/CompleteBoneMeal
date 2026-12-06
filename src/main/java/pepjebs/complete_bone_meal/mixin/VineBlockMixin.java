package pepjebs.complete_bone_meal.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import pepjebs.complete_bone_meal.CompleteBoneMealMod;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Mixin(VineBlock.class)
@Implements(@Interface(iface = BonemealableBlock.class, prefix = "bonemealable$"))
public class VineBlockMixin {

    public boolean bonemealable$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return CompleteBoneMealMod.CONFIG == null || CompleteBoneMealMod.CONFIG.enableVineBoneMeal;
    }

    public boolean bonemealable$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    public void bonemealable$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        state = state
                .setValue(VineBlock.NORTH, true)
                .setValue(VineBlock.EAST, true)
                .setValue(VineBlock.SOUTH, true)
                .setValue(VineBlock.WEST, true)
                .setValue(VineBlock.UP, true);
        Set<BlockPos> targetPositions = getGrowableLocations(level, pos, state, new HashSet<>(), 0);
        int newGrowth = random.nextInt(4) + 1;
        targetPositions = targetPositions.stream().limit(newGrowth).collect(Collectors.toSet());
        for (BlockPos target : targetPositions) {
            level.setBlockAndUpdate(target, this.getUpdatedState(state, level, target));
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private Set<BlockPos> getGrowableLocations(
            ServerLevel level,
            BlockPos currentPos,
            BlockState state,
            Set<BlockPos> visited,
            int depth) {
        Set<BlockPos> growableLocs = new HashSet<>();
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                for (int k = -1; k < 2; k++) {
                    BlockPos testing = currentPos.offset(i, j, k);
                    if (testing.equals(currentPos))
                        continue;
                    if (level.getBlockState(testing).isAir() && state.canSurvive(level, testing)
                            && !visited.contains(testing)) {
                        growableLocs.add(testing);
                    }
                }
            }
        }
        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                for (int k = -1; k < 2; k++) {
                    BlockPos testing = currentPos.offset(i, j, k);
                    if (testing.equals(currentPos) || visited.contains(testing))
                        continue;
                    if (level.getBlockState(testing).getBlock() instanceof VineBlock) {
                        visited.add(testing);
                        if (depth + 1 <= 3)
                            growableLocs.addAll(getGrowableLocations(level, testing, state, visited, depth + 1));
                    }
                }
            }
        }
        return growableLocs;
    }

    @Shadow
    private BlockState getUpdatedState(BlockState state, BlockGetter level, BlockPos pos) {
        return null;
    }
}
