package com.starlightarcana.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.starlightarcana.registry.ModAttributes;
import com.starlightarcana.registry.ModSpells;
import io.redspace.ironsspellbooks.api.item.ISpellbook;
import io.redspace.ironsspellbooks.api.spells.IPresetSpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 星辉法杖。
 *
 * <p>铁魔法里「能施法的物品」只要满足两个条件：
 * <ol>
 *   <li>实现空标记接口 {@link ISpellbook}（它没有任何方法，纯粹是个身份标记）</li>
 *   <li>物品上挂了 {@link ISpellContainer}（法术槽数据）</li>
 * </ol>
 *
 * <p>第二个条件由 {@link IPresetSpellContainer} 完成：铁魔法在物品第一次生成时
 * 会回调 initializeSpellContainer，我们在这里建好槽位并塞进预置法术。
 */
public class StarlightStaffItem extends Item implements ISpellbook, IPresetSpellContainer {

    /** 法术槽数量：法杖比法术书少，但自带威力加成 */
    private static final int SPELL_SLOTS = 3;

    public StarlightStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeSpellContainer(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        // 已经有容器就别覆盖，否则每次读档都会把玩家刻进去的法术冲掉
        if (ISpellContainer.isSpellContainer(stack)) {
            return;
        }

        // create(槽位数, 必须装备, 开启法术轮盘)
        // 用 mutableCopy() 拿可变容器：addSpell 的 4 参数版本已被标记为「将来移除」，
        // 可变容器上的 3 参数版本才是当前写法。
        ISpellContainerMutable container =
                ISpellContainer.create(SPELL_SLOTS, true, true).mutableCopy();

        // 预置两个一星法术，让法杖到手就能用
        container.addSpell(ModSpells.STARLIGHT_BOLT.get(), 1, true);
        container.addSpell(ModSpells.ASTRAL_VEIL.get(), 1, true);

        ISpellContainer.set(stack, container.toImmutable());
    }

    /**
     * 握在手里时给星辉法术强度加成。
     * MULTIPLY_TOTAL 是乘算，和铁魔法自己法杖的加成方式一致。
     */
    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(super.getDefaultAttributeModifiers(slot));

        if (slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) {
            builder.put(ModAttributes.STARLIGHT_SPELL_POWER.get(),
                    new AttributeModifier("starlight_staff_power", 0.35D,
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        return builder.build();
    }
}
