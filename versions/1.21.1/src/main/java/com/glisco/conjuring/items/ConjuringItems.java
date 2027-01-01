package com.glisco.conjuring.items;

import com.glisco.conjuring.Conjuring;
import com.glisco.conjuring.blocks.ConjuringBlocks;
import com.glisco.conjuring.items.soul_alloy_tools.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ConjuringItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Conjuring.MOD_ID);

    public static final DeferredItem<ConjuringScepter> CONJURING_SCEPTER = ITEMS.registerItem("conjuring_scepter",
            ConjuringScepter::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<SuperiorConjuringScepter> SUPERIOR_CONJURING_SCEPTER = ITEMS.registerItem("superior_conjuring_scepter",
            SuperiorConjuringScepter::new, new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<ConjuringFocus> CONJURING_FOCUS = ITEMS.registerItem("conjuring_focus",
            props -> new ConjuringFocus(false, props), new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<ConjuringFocus> STABILIZED_CONJURING_FOCUS = ITEMS.registerItem("stabilized_conjuring_focus",
            props -> new ConjuringFocus(true, props), new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<EnchiridionItem> ENCHIRIDION = ITEMS.registerItem("enchiridion",
            EnchiridionItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<SoulAlloySword> SOUL_ALLOY_SWORD = ITEMS.registerItem("soul_alloy_sword",
            SoulAlloySword::new, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<SoulAlloyPickaxe> SOUL_ALLOY_PICKAXE = ITEMS.registerItem("soul_alloy_pickaxe",
            SoulAlloyPickaxe::new, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<SoulAlloyHatchet> SOUL_ALLOY_HATCHET = ITEMS.registerItem("soul_alloy_hatchet",
            SoulAlloyHatchet::new, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<SoulAlloyShovel> SOUL_ALLOY_SHOVEL = ITEMS.registerItem("soul_alloy_shovel",
            SoulAlloyShovel::new, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<SoulAlloyScythe> SOUL_ALLOY_SCYTHE = ITEMS.registerItem("soul_alloy_scythe",
            SoulAlloyScythe::new, new Item.Properties().rarity(Rarity.UNCOMMON));

    public static final DeferredItem<Item> SOUL_ALLOY = ITEMS.registerSimpleItem("soul_alloy", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SOUL_SLICE = ITEMS.registerSimpleItem("soul_slice", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<SoulRod> SOUL_ROD = ITEMS.registerItem("soul_rod",
            SoulRod::new, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<ConjurationEssence> CONJURATION_ESSENCE = ITEMS.registerItem("conjuration_essence",
            ConjurationEssence::new, new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> LESSER_CONJURATION_ESSENCE = ITEMS.registerSimpleItem("lesser_conjuration_essence", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<DistilledSpiritItem> DISTILLED_SPIRIT = ITEMS.registerItem("distilled_spirit",
            DistilledSpiritItem::new, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));

    public static final DeferredItem<Item> GEM_SOCKET = ITEMS.registerSimpleItem("gem_socket", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CharmItem> HASTE_CHARM = ITEMS.registerItem("haste_charm",
            props -> new CharmItem(SoulAlloyTool.SoulAlloyModifier.HASTE, props), new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(8));
    public static final DeferredItem<CharmItem> IGNORANCE_CHARM = ITEMS.registerItem("ignorance_charm",
            props -> new CharmItem(SoulAlloyTool.SoulAlloyModifier.IGNORANCE, props), new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(8));
    public static final DeferredItem<CharmItem> ABUNDANCE_CHARM = ITEMS.registerItem("plentifulness_charm",
            props -> new CharmItem(SoulAlloyTool.SoulAlloyModifier.ABUNDANCE, props), new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(8));
    public static final DeferredItem<CharmItem> SCOPE_CHARM = ITEMS.registerItem("scope_charm",
            props -> new CharmItem(SoulAlloyTool.SoulAlloyModifier.SCOPE, props), new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(8));
    public static final DeferredItem<GemItem> HASTE_GEM = ITEMS.registerItem("haste_gem",
            props -> new GemItem(SoulAlloyTool.SoulAlloyModifier.HASTE, props), new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<GemItem> IGNORANCE_GEM = ITEMS.registerItem("ignorance_gem",
            props -> new GemItem(SoulAlloyTool.SoulAlloyModifier.IGNORANCE, props), new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<GemItem> ABUNDANCE_GEM = ITEMS.registerItem("abundance_gem",
            props -> new GemItem(SoulAlloyTool.SoulAlloyModifier.ABUNDANCE, props), new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<GemItem> SCOPE_GEM = ITEMS.registerItem("scope_gem",
            props -> new GemItem(SoulAlloyTool.SoulAlloyModifier.SCOPE, props), new Item.Properties().rarity(Rarity.UNCOMMON));

    public static final FoodProperties PIZZA_FOOD = new FoodProperties.Builder().nutrition(20).saturationModifier(0.75f).build();
    public static final DeferredItem<PizzaItem> PIZZA = ITEMS.registerItem("pizza",
            PizzaItem::new, new Item.Properties().food(PIZZA_FOOD));

    public static final DeferredItem<BlockItem> CONJURER = ITEMS.registerSimpleBlockItem(ConjuringBlocks.CONJURER);
    public static final DeferredItem<BlockItem> SOULFIRE_FORGE = ITEMS.registerSimpleBlockItem(ConjuringBlocks.SOULFIRE_FORGE);
    public static final DeferredItem<BlockItem> BLACKSTONE_PEDESTAL = ITEMS.registerSimpleBlockItem(ConjuringBlocks.BLACKSTONE_PEDESTAL);
    public static final DeferredItem<BlockItem> SOUL_FUNNEL = ITEMS.registerSimpleBlockItem(ConjuringBlocks.SOUL_FUNNEL);
    public static final DeferredItem<BlockItem> SOUL_WEAVER = ITEMS.registerSimpleBlockItem(ConjuringBlocks.SOUL_WEAVER);
    public static final DeferredItem<BlockItem> GEM_TINKERER = ITEMS.registerSimpleBlockItem(ConjuringBlocks.GEM_TINKERER);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
