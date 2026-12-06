package pepjebs.complete_bone_meal.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import pepjebs.complete_bone_meal.CompleteBoneMealMod;

@Mixin(NetherWartBlock.class)
@Implements(@Interface(iface = BonemealableBlock.class, prefix = "bonemealable$"))
public class NetherWartBlockMixin {

    public boolean bonemealable$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return CompleteBoneMealMod.CONFIG == null || CompleteBoneMealMod.CONFIG.enableNetherWartBoneMeal;
    }

    public boolean bonemealable$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return state.getValue(NetherWartBlock.AGE) != 3;
    }

    public void bonemealable$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        int growth = random.nextInt(2) + 1;
        int currentAge = state.getValue(NetherWartBlock.AGE);
        level.setBlock(pos, state.setValue(NetherWartBlock.AGE, Math.min(currentAge + growth, 3)), Block.UPDATE_CLIENTS);
    }
}
