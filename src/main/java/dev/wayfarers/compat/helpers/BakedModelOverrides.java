package dev.wayfarers.compat.helpers;

import java.util.HashSet;
import java.util.Set;

import dev.wayfarers.compat.hook.Scope;
import dev.wayfarers.compat.util.WayfarersCompatHelper;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.WeightedBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Wayfarer's Compat: "does this model need NeoForge's answer?" for the block render type and ambient occlusion hooks (vanilla
 * section compiler, BlockRenderDispatcher#renderSingleBlock and Sodium's FabricModelAccess/FabricBlockAccess).
 * <p>
 * A plain {@link WayfarersCompatHelper.MethodOverrideCheck} against {@link IBakedModelExtension} is true for practically every
 * vanilla block model: {@code SimpleBakedModelInject} merges {@code getRenderTypes} into {@link SimpleBakedModel}, and
 * {@code MultiPartBakedModelInject}, {@code WeightedBakedModelInject} and {@code ForwardingBakedModelMixin} merge
 * delegating {@code getRenderTypes} / {@code useAmbientOcclusion} into {@link MultiPartBakedModel},
 * {@link WeightedBakedModel} and Fabric API's {@link ForwardingBakedModel}. So these classes are answered here instead:
 * <ul>
 *     <li>a subclass that overrides the NeoForge method itself counts (against the vanilla class that holds the merged
 *     method),</li>
 *     <li>{@link SimpleBakedModel} counts only when it was baked with a non-empty RenderTypeGroup ({@code render_type}
 *     in its model json, or a NeoForge geometry that set one),</li>
 *     <li>the delegating ones count when a model they delegate to counts (for MultiPart and Weighted cached per model,
 *     their children never change after baking).</li>
 * </ul>
 * Any other class counts when it overrides the NeoForge method (a NeoForge model, BakedModelWrapper, ...). Every
 * check is a ClassValue lookup plus at most a field read, nothing is allocated per call.
 * <p>
 * When a model doesn't count, NeoForge's own answer is the vanilla one: {@code IBakedModelExtension#getRenderTypes}
 * returns {@code ItemBlockRenderTypes.getRenderLayers(state)}, which is {@code ItemBlockRenderTypes.getChunkRenderType(state)}
 * as a set, unless a NeoForge mod gave the block several layers with {@code ItemBlockRenderTypes.setRenderLayer}
 * (see {@link #hasMultipleRenderLayers}); and {@code IBakedModelExtension#useAmbientOcclusion} returns DEFAULT/FALSE from
 * {@code useAmbientOcclusion()}.
 */
public final class BakedModelOverrides {
    /** Implemented by {@code SimpleBakedModelInject}. */
    public interface RenderTypeGroupHolder {
        /** True when the model was baked with a non-empty RenderTypeGroup. */
        boolean wayfarerscompat$hasBlockRenderTypes();
    }

    /** Implemented by {@code MultiPartBakedModelInject} and {@code WeightedBakedModelInject}. */
    public interface Composite {
        /** True when any child model has NeoForge block render types ({@link #hasNeoBlockRenderTypes}); cached per model. */
        boolean wayfarerscompat$hasNeoBlockRenderTypes();

        /** The model whose {@code useAmbientOcclusion} the composite returns, in vanilla and in Wayfarer's Compat's NeoForge override. */
        BakedModel wayfarerscompat$getAmbientOcclusionDelegate();
    }

    /** Implemented by {@code ForwardingBakedModelMixin}. */
    public interface Forwarding {
        BakedModel wayfarerscompat$getWrapped();
    }

    private static final Class<?>[] GET_RENDER_TYPES_ARGS = { BlockState.class, RandomSource.class, ModelData.class };
    private static final Class<?>[] USE_AMBIENT_OCCLUSION_ARGS = { BlockState.class, ModelData.class, RenderType.class };

    private static final WayfarersCompatHelper.MethodOverrideCheck GET_RENDER_TYPES = WayfarersCompatHelper.MethodOverrideCheck.of(IBakedModelExtension.class, "getRenderTypes", GET_RENDER_TYPES_ARGS);
    private static final WayfarersCompatHelper.MethodOverrideCheck SIMPLE_GET_RENDER_TYPES = WayfarersCompatHelper.MethodOverrideCheck.of(SimpleBakedModel.class, "getRenderTypes", GET_RENDER_TYPES_ARGS);
    private static final WayfarersCompatHelper.MethodOverrideCheck MULTI_PART_GET_RENDER_TYPES = WayfarersCompatHelper.MethodOverrideCheck.of(MultiPartBakedModel.class, "getRenderTypes", GET_RENDER_TYPES_ARGS);
    private static final WayfarersCompatHelper.MethodOverrideCheck WEIGHTED_GET_RENDER_TYPES = WayfarersCompatHelper.MethodOverrideCheck.of(WeightedBakedModel.class, "getRenderTypes", GET_RENDER_TYPES_ARGS);
    private static final WayfarersCompatHelper.MethodOverrideCheck FORWARDING_GET_RENDER_TYPES = WayfarersCompatHelper.MethodOverrideCheck.of(ForwardingBakedModel.class, "getRenderTypes", GET_RENDER_TYPES_ARGS);

    private static final WayfarersCompatHelper.MethodOverrideCheck USE_AMBIENT_OCCLUSION = WayfarersCompatHelper.MethodOverrideCheck.of(IBakedModelExtension.class, "useAmbientOcclusion", USE_AMBIENT_OCCLUSION_ARGS);
    private static final WayfarersCompatHelper.MethodOverrideCheck MULTI_PART_USE_AMBIENT_OCCLUSION = WayfarersCompatHelper.MethodOverrideCheck.of(MultiPartBakedModel.class, "useAmbientOcclusion", USE_AMBIENT_OCCLUSION_ARGS);
    private static final WayfarersCompatHelper.MethodOverrideCheck WEIGHTED_USE_AMBIENT_OCCLUSION = WayfarersCompatHelper.MethodOverrideCheck.of(WeightedBakedModel.class, "useAmbientOcclusion", USE_AMBIENT_OCCLUSION_ARGS);
    private static final WayfarersCompatHelper.MethodOverrideCheck FORWARDING_USE_AMBIENT_OCCLUSION = WayfarersCompatHelper.MethodOverrideCheck.of(ForwardingBakedModel.class, "useAmbientOcclusion", USE_AMBIENT_OCCLUSION_ARGS);

    /**
     * Blocks a NeoForge mod gave more than one render layer through {@code ItemBlockRenderTypes.setRenderLayer}. Only
     * written while the client loads, so it is replaced as a whole (copy on write) and read without a lock.
     */
    private static volatile Set<Block> multipleRenderLayerBlocks = Set.of();

    private BakedModelOverrides() {}

    /** The vanilla methods behind the NeoForge ones a forwarding model merges. A nested class: the names need a running loader. */
    private static final class Plain {
        static final WayfarersCompatHelper.MethodOverrideCheck QUADS = of("method_4707", "(Lnet/minecraft/class_2680;Lnet/minecraft/class_2350;Lnet/minecraft/class_5819;)Ljava/util/List;", BlockState.class, Direction.class, RandomSource.class);
        static final WayfarersCompatHelper.MethodOverrideCheck AMBIENT_OCCLUSION = of("method_4708", "()Z");
        static final WayfarersCompatHelper.MethodOverrideCheck PARTICLE_ICON = of("method_4711", "()Lnet/minecraft/class_1058;");
        static final WayfarersCompatHelper.MethodOverrideCheck TRANSFORMS = of("method_4709", "()Lnet/minecraft/class_809;");

        private static WayfarersCompatHelper.MethodOverrideCheck of(String name, String descriptor, Class<?>... args) {
            return WayfarersCompatHelper.MethodOverrideCheck.of(ForwardingBakedModel.class,
                WayfarersCompatHelper.INSTANCE.mapVanillaMethodName("net.minecraft.class_1087", name, descriptor), args);
        }
    }

    /** True for a model of NeoForge or of a NeoForge mod, or one that wraps such a model. */
    public static boolean isNeoModel(BakedModel model) {
        if (Scope.isNeoObject(model) || model.getClass().getName().startsWith("net.neoforged."))
            return true;

        if (model instanceof ForwardingBakedModel) {
            BakedModel wrapped = ((Forwarding) model).wayfarerscompat$getWrapped();
            return wrapped != null && wrapped != model && isNeoModel(wrapped);
        }

        return (model instanceof SimpleBakedModel || model instanceof MultiPartBakedModel || model instanceof WeightedBakedModel)
            && hasNeoBlockRenderTypes(model);
    }

    /**
     * Whether a NeoForge method of a forwarding model goes to the wrapped model: only around a NeoForge model, and never past an
     * override of the plain method by the wrapper itself. Otherwise NeoForge's default answers, which asks the wrapper.
     */
    public static boolean forwardsQuads(BakedModel wrapper, BakedModel wrapped) {
        return isNeoModel(wrapped) && !Plain.QUADS.test(wrapper.getClass());
    }

    public static boolean forwardsAmbientOcclusion(BakedModel wrapper, BakedModel wrapped) {
        return isNeoModel(wrapped) && !Plain.AMBIENT_OCCLUSION.test(wrapper.getClass());
    }

    public static boolean forwardsParticleIcon(BakedModel wrapper, BakedModel wrapped) {
        return isNeoModel(wrapped) && !Plain.PARTICLE_ICON.test(wrapper.getClass());
    }

    public static boolean forwardsTransforms(BakedModel wrapper, BakedModel wrapped) {
        return isNeoModel(wrapped) && !Plain.TRANSFORMS.test(wrapper.getClass());
    }

    /**
     * True when the block render types of this model in this state have to come from NeoForge's
     * {@code getRenderTypes}; false when they are the single vanilla chunk layer {@code ItemBlockRenderTypes.getChunkRenderType(state)}.
     */
    public static boolean usesNeoBlockRenderTypes(BakedModel model, BlockState state) {
        return hasNeoBlockRenderTypes(model) || hasMultipleRenderLayers(state.getBlock());
    }

    /**
     * True when the quads and model data of this model in this state have to come from NeoForge's overloads with a ModelData and
     * a RenderType. For the models vanilla bakes (and their Wayfarer's Compat merges) that is only so when NeoForge block render types are
     * involved, because their NeoForge overloads answer what the plain ones do for one layer. Any other class that overrides them
     * decides for itself.
     */
    public static boolean usesNeoQuads(BakedModel model, BlockState state) {
        Class<?> modelClass = model.getClass();

        if (modelClass == SimpleBakedModel.class || modelClass == MultiPartBakedModel.class || modelClass == WeightedBakedModel.class)
            return usesNeoBlockRenderTypes(model, state);

        return true;
    }

    /** True when the model (or a model it delegates to) has its own NeoForge block render types. */
    public static boolean hasNeoBlockRenderTypes(BakedModel model) {
        Class<?> modelClass = model.getClass();

        if (model instanceof SimpleBakedModel) {
            return SIMPLE_GET_RENDER_TYPES.test(modelClass) || ((RenderTypeGroupHolder) model).wayfarerscompat$hasBlockRenderTypes();
        }

        if (model instanceof MultiPartBakedModel) {
            return MULTI_PART_GET_RENDER_TYPES.test(modelClass) || ((Composite) model).wayfarerscompat$hasNeoBlockRenderTypes();
        }

        if (model instanceof WeightedBakedModel) {
            return WEIGHTED_GET_RENDER_TYPES.test(modelClass) || ((Composite) model).wayfarerscompat$hasNeoBlockRenderTypes();
        }

        if (model instanceof ForwardingBakedModel) {
            if (FORWARDING_GET_RENDER_TYPES.test(modelClass))
                return true;

            BakedModel wrapped = ((Forwarding) model).wayfarerscompat$getWrapped();
            return wrapped != null && wrapped != model && hasNeoBlockRenderTypes(wrapped);
        }

        return GET_RENDER_TYPES.test(modelClass);
    }

    /**
     * True when {@code useAmbientOcclusion(BlockState, ModelData, RenderType)} of this model (or of the model it
     * delegates to) is a real NeoForge override, i.e. can answer something else than {@code useAmbientOcclusion()}.
     */
    public static boolean overridesAmbientOcclusion(BakedModel model) {
        Class<?> modelClass = model.getClass();

        if (model instanceof MultiPartBakedModel) {
            return MULTI_PART_USE_AMBIENT_OCCLUSION.test(modelClass) || overridesAmbientOcclusionOfDelegate(model, ((Composite) model).wayfarerscompat$getAmbientOcclusionDelegate());
        }

        if (model instanceof WeightedBakedModel) {
            return WEIGHTED_USE_AMBIENT_OCCLUSION.test(modelClass) || overridesAmbientOcclusionOfDelegate(model, ((Composite) model).wayfarerscompat$getAmbientOcclusionDelegate());
        }

        if (model instanceof ForwardingBakedModel) {
            return FORWARDING_USE_AMBIENT_OCCLUSION.test(modelClass) || overridesAmbientOcclusionOfDelegate(model, ((Forwarding) model).wayfarerscompat$getWrapped());
        }

        return USE_AMBIENT_OCCLUSION.test(modelClass);
    }

    private static boolean overridesAmbientOcclusionOfDelegate(BakedModel model, BakedModel delegate) {
        return delegate != null && delegate != model && overridesAmbientOcclusion(delegate);
    }

    /** True when a NeoForge mod gave this block more than one render layer. */
    public static boolean hasMultipleRenderLayers(Block block) {
        Set<Block> blocks = multipleRenderLayerBlocks;
        return !blocks.isEmpty() && blocks.contains(block);
    }

    /** Called by {@code ItemBlockRenderTypesInjection.setRenderLayer(Block, ChunkRenderTypeSet)}. */
    public static synchronized void onRenderLayersSet(Block block, ChunkRenderTypeSet layers) {
        boolean multiple = layers.wayfarerscompat$size() > 1;

        if (multiple == multipleRenderLayerBlocks.contains(block))
            return;

        Set<Block> blocks = new HashSet<>(multipleRenderLayerBlocks);

        if (multiple)
            blocks.add(block);
        else
            blocks.remove(block);

        multipleRenderLayerBlocks = Set.copyOf(blocks);
    }
}
