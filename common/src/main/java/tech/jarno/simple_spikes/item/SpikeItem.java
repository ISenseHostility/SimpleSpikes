package tech.jarno.simple_spikes.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.SpikeMaterial;
import tech.jarno.simple_spikes.block.SpikeType;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;

import java.util.function.Consumer;

/**
 * The item for a spike. Its tooltip shows the damage per hit from the config, which on a server is the server's value,
 * and the material's special effects.
 */
public class SpikeItem extends BlockItem {

    public static final String DAMAGE_KEY = tooltipKey("damage");
    public static final String HARMLESS_KEY = tooltipKey("harmless");
    public static final String NEVER_KILLS_KEY = tooltipKey("never_kills");
    public static final String IGNORES_ARMOR_KEY = tooltipKey("ignores_armor");
    public static final String BOUNCY_KEY = tooltipKey("bouncy");
    public static final String STRONGER_WATERLOGGED_KEY = tooltipKey("stronger_waterlogged");
    public static final String BLAST_PROOF_KEY = tooltipKey("blast_proof");
    public static final String WEAKENS_WITH_AGE_KEY = tooltipKey("weakens_with_age");

    private final SpikeType type;

    public SpikeItem(SpikeType type, Block block, Properties properties) {
        super(block, properties);
        this.type = type;
    }

    private static String tooltipKey(String name) {
        return "tooltip." + SimpleSpikes.MOD_ID + "." + name;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);

        SpikeMaterial material = type.getMaterial();
        float damage = type.getDamage();
        if (damage > 0) {
            String amount = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(damage);
            builder.accept(Component.translatable(DAMAGE_KEY, amount).withStyle(ChatFormatting.GRAY));
        } else {
            builder.accept(Component.translatable(HARMLESS_KEY).withStyle(ChatFormatting.GRAY));
        }

        // Effects that change nothing when the spike does no damage are left out.
        if (damage > 0 && material.neverKills()) {
            builder.accept(Component.translatable(NEVER_KILLS_KEY).withStyle(ChatFormatting.BLUE));
        }
        if (damage > 0 && material.ignoresArmor()) {
            builder.accept(Component.translatable(IGNORES_ARMOR_KEY).withStyle(ChatFormatting.BLUE));
        }
        if (damage > 0 && material.isStrongerWaterlogged()) {
            builder.accept(Component.translatable(STRONGER_WATERLOGGED_KEY).withStyle(ChatFormatting.BLUE));
        }
        if (damage > 0 && type.getNextAge().isPresent() && SimpleSpikesConfig.get().damage.copperWeakensWithAge) {
            builder.accept(Component.translatable(WEAKENS_WITH_AGE_KEY).withStyle(ChatFormatting.BLUE));
        }
        if (material.isBouncy()) {
            builder.accept(Component.translatable(BOUNCY_KEY).withStyle(ChatFormatting.BLUE));
        }
        if (material.isBlastProof()) {
            builder.accept(Component.translatable(BLAST_PROOF_KEY).withStyle(ChatFormatting.BLUE));
        }
    }
}
