package pepjebs.complete_bone_meal.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CoralBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import pepjebs.complete_bone_meal.CompleteBoneMealMod;

@Mixin(CoralBlock.class)
@Implements(@Interface(iface = BonemealableBlock.class, prefix = "bonemealable$"))
public class CoralBlockBlockMixin {

    public boolean bonemealable$isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return CompleteBoneMealMod.CONFIG == null || CompleteBoneMealMod.CONFIG.enableCoralBoneMeal;
    }

    public boolean bonemealable$isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return scanForWater(level, pos);
    }

    public void bonemealable$performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        // e.g. minecraft:horn_coral_block -> complete_bone_meal:coral_from_bone_meal/horn
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        if (!path.endsWith("_coral_block")) {
            return;
        }
        String color = path.substring(0, path.length() - "_coral_block".length());
        var featureKey = ResourceKey.create(Registries.FEATURE,
                Identifier.fromNamespaceAndPath(CompleteBoneMealMod.MOD_ID, "coral_from_bone_meal/" + color));
        level.registryAccess().lookupOrThrow(Registries.FEATURE).get(featureKey).ifPresent(feature ->
                feature.value().place(level, level.getChunkSource().getGenerator(), random, pos));
    }

    @Shadow
    protected boolean scanForWater(BlockGetter level, BlockPos pos) {
        return false;
    }
}
