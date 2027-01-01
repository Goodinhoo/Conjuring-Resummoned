package com.glisco.conjuring.items.soul_alloy_tools;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.items.ConjuringItems;
import com.glisco.conjuring.shim.WorldOps;
import com.glisco.conjuring.util.ConjuringParticleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

public class SoulAlloyToolAbilities {

    public static final Predicate<BlockState> NO_TOOL_OVERRIDE = blockState -> false;

    private static final Map<DamageContainer, PendingHit> PENDING_HITS = new WeakHashMap<>();

    private static final class PendingHit {
        float pierce;
        float pierceFraction;
        boolean sweep;
    }

    public static void registerCommonEvents() {
        NeoForge.EVENT_BUS.addListener(SoulAlloyToolAbilities::onBreakBlock);
        NeoForge.EVENT_BUS.addListener(SoulAlloyToolAbilities::onAttributeModifier);
        NeoForge.EVENT_BUS.addListener(SoulAlloyToolAbilities::onGetEnchantmentLevel);
        NeoForge.EVENT_BUS.addListener(SoulAlloyToolAbilities::onSweepAttack);
        NeoForge.EVENT_BUS.addListener(SoulAlloyToolAbilities::onShieldBlock);
        NeoForge.EVENT_BUS.addListener(SoulAlloyToolAbilities::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(SoulAlloyToolAbilities::onLivingDamagePre);
    }

    private static void onBreakBlock(BreakBlockEvent event) {
        if (event.isCanceled()) return;
        if (!(event.getLevel() instanceof ServerLevel server)) return;

        Player player = event.getPlayer();
        if (!SoulAlloyToolAbilities.canAoeDig(player)) return;
        if (!(player.getMainHandItem().getItem() instanceof SoulAlloyTool tool)) return;

        final var playerStack = player.getMainHandItem();

        for (BlockPos pos : SoulAlloyToolAbilities.getBlocksToDig(player, tool.getAoeToolOverridePredicate())) {
            WorldOps.breakBlockWithItem(server, pos, playerStack, player);

            playerStack.hurtAndBreak(SoulAlloyTool.getModifierLevel(playerStack, SoulAlloyTool.SoulAlloyModifier.SCOPE) * 2, player, EquipmentSlot.MAINHAND);
        }
    }

    private static void onAttributeModifier(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() != ConjuringItems.SOUL_ALLOY_SWORD.get()) return;

        int hasteLevel = SoulAlloyTool.getModifierLevel(stack, SoulAlloyTool.SoulAlloyModifier.HASTE);
        if (hasteLevel < 1) return;

        event.removeModifier(Attributes.ATTACK_SPEED, Item.BASE_ATTACK_SPEED_ID);
        event.addModifier(Attributes.ATTACK_SPEED,
                new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                        -2.4f + Math.pow(hasteLevel, Conjuring.CONFIG.tools_config.sword_haste_exponent()),
                        AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }

    private static void onGetEnchantmentLevel(GetEnchantmentLevelEvent event) {
        ItemInstance instance = event.getStack();
        if (!(instance instanceof ItemStack stack)) return;

        Item item = stack.getItem();
        if (!(item instanceof SoulAlloyTool)) return;

        boolean isSword = item == ConjuringItems.SOUL_ALLOY_SWORD.get();

        if (!isSword) {
            if (event.isTargetting(Enchantments.EFFICIENCY)) {
                int haste = SoulAlloyTool.getModifierLevel(stack, SoulAlloyTool.SoulAlloyModifier.HASTE);
                if (haste > 0) addEnchantmentLevel(event, Enchantments.EFFICIENCY, haste);
            }
            if (event.isTargetting(Enchantments.UNBREAKING)) {
                int ignorance = SoulAlloyTool.getModifierLevel(stack, SoulAlloyTool.SoulAlloyModifier.IGNORANCE);
                if (ignorance > 0) addEnchantmentLevel(event, Enchantments.UNBREAKING, ignorance);
            }
        }

        if (item == ConjuringItems.SOUL_ALLOY_SWORD.get() || item == ConjuringItems.SOUL_ALLOY_HATCHET.get()) {
            if (event.isTargetting(Enchantments.LOOTING)) {
                int abundance = SoulAlloyTool.getModifierLevel(stack, SoulAlloyTool.SoulAlloyModifier.ABUNDANCE);
                if (abundance > 0) addEnchantmentLevel(event, Enchantments.LOOTING, abundance);
            }
        }

        if (item == ConjuringItems.SOUL_ALLOY_PICKAXE.get()
                || item == ConjuringItems.SOUL_ALLOY_SHOVEL.get()
                || item == ConjuringItems.SOUL_ALLOY_SCYTHE.get()) {
            if (event.isTargetting(Enchantments.FORTUNE)) {
                int abundance = SoulAlloyTool.getModifierLevel(stack, SoulAlloyTool.SoulAlloyModifier.ABUNDANCE);
                if (abundance > 0) addEnchantmentLevel(event, Enchantments.FORTUNE, abundance);
            }
        }
    }

    private static void addEnchantmentLevel(GetEnchantmentLevelEvent event, ResourceKey<Enchantment> key, int amount) {
        event.getHolder(key).ifPresent(holder -> {
            Holder<Enchantment> enchantment = holder;
            int current = event.getEnchantments().getLevel(enchantment);
            event.getEnchantments().set(enchantment, current + amount);
        });
    }

    private static void onSweepAttack(SweepAttackEvent event) {
        if (canAoeHit(event.getEntity())) {
            event.setSweeping(false);
        }
    }

    private static void onShieldBlock(LivingShieldBlockEvent event) {
        PendingHit pending = PENDING_HITS.get(event.getDamageContainer());
        if (pending == null || pending.pierce <= 0) return;
        if (!event.getBlocked()) return;

        float blocked = event.getBlockedDamage();
        if (blocked <= 0) return;
        if (pending.pierceFraction <= 0 || pending.pierceFraction >= 1) return;

        float remaining = Math.max(0, event.getDamageContainer().getNewDamage() - blocked);
        pending.pierce = remaining * pending.pierceFraction / (1.0f - pending.pierceFraction);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();

        if (!source.is(DamageTypes.PLAYER_ATTACK)) return;
        if (!(source.getEntity() instanceof Player player)) return;
        if (!(victim.level() instanceof ServerLevel)) return;

        float amount = event.getAmount();
        if (amount <= 0) return;

        PendingHit pending = null;

        // Armor piercing from Ignorance: split part of the hit off before armor reductions
        boolean alreadyPiercing = source instanceof CopycatPlayerDamageSource copycat && copycat.isArmorPiercing();
        if (!alreadyPiercing && canArmorPierce(player)) {
            int ignoranceLevel = SoulAlloyTool.getModifierLevel(player.getMainHandItem(), SoulAlloyTool.SoulAlloyModifier.IGNORANCE);
            float fraction = ignoranceLevel * Conjuring.CONFIG.tools_config.sword_ignorance_multiplier();
            if (fraction > 0) {
                fraction = Math.min(1.0f, fraction);
                float pierceDamage = amount * fraction;
                amount -= pierceDamage;
                event.setAmount(amount);

                pending = new PendingHit();
                pending.pierce = pierceDamage;
                pending.pierceFraction = fraction;
                PENDING_HITS.put(event.getContainer(), pending);
            }
        }

        // Scope sweep: damage nearby entities when hitting with a player attack
        if (source instanceof CopycatPlayerDamageSource) return;
        if (!canAoeHit(player)) return;

        if (pending == null) {
            pending = new PendingHit();
            PENDING_HITS.put(event.getContainer(), pending);
        }
        pending.sweep = true;
    }

    private static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        PendingHit pending = PENDING_HITS.remove(event.getContainer());
        if (pending == null) return;

        DamageContainer container = event.getContainer();
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();

        float mainPreArmor = container.getNewDamage()
                + container.getReduction(DamageContainer.Reduction.ARMOR)
                + container.getReduction(DamageContainer.Reduction.ENCHANTMENTS)
                + container.getReduction(DamageContainer.Reduction.MOB_EFFECTS)
                + container.getReduction(DamageContainer.Reduction.INNATE_RESISTANCE);

        if (pending.pierce > 0) {
            event.setNewDamage(container.getNewDamage() + pending.pierce);
        }

        if (!pending.sweep) return;
        if (mainPreArmor <= 0) return;
        if (!(victim.level() instanceof ServerLevel server)) return;
        if (!(source.getEntity() instanceof Player player)) return;
        if (!canAoeHit(player)) return;

        ItemStack stack = player.getMainHandItem();
        int scopeLevel = SoulAlloyTool.getModifierLevel(stack, SoulAlloyTool.SoulAlloyModifier.SCOPE);
        int range = 2 + scopeLevel;

        // Mirror original box built from victim position (not bounding box)
        List<LivingEntity> entities = new ArrayList<>(server.getEntitiesOfClass(LivingEntity.class,
                new net.minecraft.world.phys.AABB(
                        victim.getX() - range, victim.getY() - 1, victim.getZ() - range,
                        victim.getX() + range, victim.getY() + 1, victim.getZ() + range),
                entity -> entity instanceof LivingEntity && entity != victim));
        entities.remove(player);

        int maxEntities = Conjuring.CONFIG.tools_config.sword_scope_max_entities();
        for (int i = 0; i < maxEntities && i < entities.size(); i++) {
            LivingEntity target = entities.get(i);
            target.hurtServer(server, new CopycatPlayerDamageSource(player), mainPreArmor * Conjuring.CONFIG.tools_config.sword_scope_damage_multiplier() * scopeLevel);
            stack.hurtAndBreak(4 * scopeLevel, player, EquipmentSlot.MAINHAND);

            if (!server.isClientSide()) {
                ConjuringParticleEvents.LINE.spawn(server, victim.position(), new ConjuringParticleEvents.Line(
                        victim.position().add(0, 0.25 + victim.getRandom().nextDouble(), 0),
                        target.position().add(0, 0.25 + target.getRandom().nextDouble(), 0)
                ));
            }
        }
    }

    public static boolean canAoeDig(Player player) {
        return player.getMainHandItem().getItem() instanceof SoulAlloyTool
                && SoulAlloyTool.isSecondaryEnabled(player.getMainHandItem())
                && SoulAlloyTool.getModifiers(player.getMainHandItem()).containsKey(SoulAlloyTool.SoulAlloyModifier.SCOPE);
    }

    public static boolean canArmorPierce(Player player) {
        return player.getMainHandItem().getItem() == ConjuringItems.SOUL_ALLOY_SWORD.get()
                && SoulAlloyTool.getModifierLevel(player.getMainHandItem(), SoulAlloyTool.SoulAlloyModifier.IGNORANCE) > 0;
    }

    public static boolean canAoeHit(Player player) {
        return player.getMainHandItem().getItem() == ConjuringItems.SOUL_ALLOY_SWORD.get()
                && SoulAlloyTool.isSecondaryEnabled(player.getMainHandItem())
                && SoulAlloyTool.getModifierLevel(player.getMainHandItem(), SoulAlloyTool.SoulAlloyModifier.SCOPE) > 0;
    }

    public static List<BlockPos> getBlocksToDig(Player player, Predicate<BlockState> toolOverridePredicate) {

        if ((!(player.getMainHandItem().getItem() instanceof SoulAlloyTool tool)) || !tool.canAoeDig())
            return Collections.emptyList();

        List<BlockPos> blocksToDig = new ArrayList<>();

        HitResult target = player.pick(player.hasInfiniteMaterials() ? 5.0F : 4.5F, 0, false);
        if (target.getType() != HitResult.Type.BLOCK) return blocksToDig;

        BlockPos hit = ((BlockHitResult) target).getBlockPos();
        BlockPos origin = hit;
        Direction side = ((BlockHitResult) target).getDirection();
        int scopeLevel = SoulAlloyTool.getModifiers(player.getMainHandItem()).get(SoulAlloyTool.SoulAlloyModifier.SCOPE);

        final var targetState = player.level().getBlockState(hit);
        if (!toolOverridePredicate.test(targetState) && player.getMainHandItem().getDestroySpeed(targetState) == 1)
            return blocksToDig;

        switch (side.getAxis()) {
            case X -> {
                hit = hit.offset(0, -1 * scopeLevel, -1 * scopeLevel);
                for (int i = 0; i < 1 + 2 * scopeLevel; i++) {
                    for (int j = 0; j < 1 + 2 * scopeLevel; j++) {
                        blocksToDig.add(hit.offset(0, i, j));
                    }
                }
            }
            case Y -> {
                hit = hit.offset(-1 * scopeLevel, 0, -1 * scopeLevel);
                for (int i = 0; i < 1 + 2 * scopeLevel; i++) {
                    for (int j = 0; j < 1 + 2 * scopeLevel; j++) {
                        blocksToDig.add(hit.offset(j, 0, i));
                    }
                }
            }
            case Z -> {
                hit = hit.offset(-1 * scopeLevel, -1 * scopeLevel, 0);
                for (int i = 0; i < 1 + 2 * scopeLevel; i++) {
                    for (int j = 0; j < 1 + 2 * scopeLevel; j++) {
                        blocksToDig.add(hit.offset(j, i, 0));
                    }
                }
            }
        }

        blocksToDig.remove(origin);
        blocksToDig.removeIf(blockPos -> {
            var state = player.level().getBlockState(blockPos);
            if (state.getDestroySpeed(player.level(), blockPos) < 0) return true;
            if (toolOverridePredicate.test(state)) return false;

            return player.getMainHandItem().getDestroySpeed(state) <= 1;
        });

        return blocksToDig;
    }

}
