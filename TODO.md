# TODO - Port Conjuring Resummoned para NeoForge 26.1.2

Legenda: [ ] pendente | [~] em andamento | [x] concluido | [!] inconclusivo (dependencia externa indisponivel)

## Classes principais (88)
- [x] `com/glisco/conjuring/blocks/BlackstonePedestalBlock.java`
- [x] `com/glisco/conjuring/blocks/BlackstonePedestalBlockEntity.java`
- [x] `com/glisco/conjuring/blocks/conjurer/ConjurerBlock.java`
- [x] `com/glisco/conjuring/blocks/conjurer/ConjurerBlockEntity.java`
- [x] `com/glisco/conjuring/blocks/conjurer/ConjurerHelper.java`
- [x] `com/glisco/conjuring/blocks/conjurer/ConjurerLogic.java`
- [x] `com/glisco/conjuring/blocks/ConjuringBlocks.java`
- [x] `com/glisco/conjuring/blocks/gem_tinkerer/GemTinkererBlock.java`
- [x] `com/glisco/conjuring/blocks/gem_tinkerer/GemTinkererBlockEntity.java`
- [x] `com/glisco/conjuring/blocks/gem_tinkerer/GemTinkererRecipe.java`
- [x] `com/glisco/conjuring/blocks/gem_tinkerer/GemTinkererRecipeSerializer.java`
- [x] `com/glisco/conjuring/blocks/RitualCore.java`
- [x] `com/glisco/conjuring/blocks/soul_weaver/SoulWeaverBlock.java`
- [x] `com/glisco/conjuring/blocks/soul_weaver/SoulWeaverBlockEntity.java`
- [x] `com/glisco/conjuring/blocks/soul_weaver/SoulWeaverRecipe.java`
- [x] `com/glisco/conjuring/blocks/soul_weaver/SoulWeaverRecipeJson.java`
- [x] `com/glisco/conjuring/blocks/soul_weaver/SoulWeaverRecipeSerializer.java`
- [x] `com/glisco/conjuring/blocks/soulfire_forge/SoulfireForgeBlock.java`
- [x] `com/glisco/conjuring/blocks/soulfire_forge/SoulfireForgeBlockEntity.java`
- [x] `com/glisco/conjuring/blocks/soulfire_forge/SoulfireForgeRecipe.java`
- [x] `com/glisco/conjuring/blocks/soulfire_forge/SoulfireForgeRecipeModel.java`
- [x] `com/glisco/conjuring/blocks/soulfire_forge/SoulfireForgeRecipeSerializer.java`
- [x] `com/glisco/conjuring/blocks/SoulFunnelBlock.java`
- [x] `com/glisco/conjuring/blocks/SoulFunnelBlockEntity.java`
- [x] `com/glisco/conjuring/client/ber/BlackstonePedestalBlockEntityRenderer.java`
- [x] `com/glisco/conjuring/client/ber/ConjurerBlockEntityRenderer.java`
- [x] `com/glisco/conjuring/client/ber/GemTinkererBlockEntityRenderer.java`
- [x] `com/glisco/conjuring/client/ber/SoulFunnelBlockEntityRenderer.java`
- [x] `com/glisco/conjuring/client/ber/SoulWeaverBlockEntityRenderer.java`
- [x] `com/glisco/conjuring/client/ConjuringClient.java`
- [x] `com/glisco/conjuring/client/ui/ConjurerScreen.java`
- [x] `com/glisco/conjuring/client/ui/SoulfireForgeScreen.java`
- [!] `com/glisco/conjuring/compat/patchouli/SoulfireForgeProcessor.java`
- [!] `com/glisco/conjuring/compat/rei/ConjuringClientPlugin.java`
- [!] `com/glisco/conjuring/compat/rei/ConjuringCommonPlugin.java`
- [!] `com/glisco/conjuring/compat/rei/GemTinkeringCategory.java`
- [!] `com/glisco/conjuring/compat/rei/GemTinkeringDisplay.java`
- [!] `com/glisco/conjuring/compat/rei/SoulfireForgeCategory.java`
- [!] `com/glisco/conjuring/compat/rei/SoulfireForgeDisplay.java`
- [!] `com/glisco/conjuring/compat/rei/SoulfireForgeMenuInfo.java`
- [!] `com/glisco/conjuring/compat/rei/SoulWeavingCategory.java`
- [!] `com/glisco/conjuring/compat/rei/SoulWeavingDisplay.java`
- [x] `com/glisco/conjuring/Conjuring.java`
- [x] `com/glisco/conjuring/ConjuringConfigModel.java`
- [x] `com/glisco/conjuring/entities/SoulDiggerEntity.java`
- [x] `com/glisco/conjuring/entities/SoulEntity.java`
- [x] `com/glisco/conjuring/entities/SoulEntityRenderer.java`
- [x] `com/glisco/conjuring/entities/SoulFellerEntity.java`
- [x] `com/glisco/conjuring/entities/SoulHarvesterEntity.java`
- [x] `com/glisco/conjuring/entities/SoulMagnetEntity.java`
- [x] `com/glisco/conjuring/entities/SoulProjectileEntity.java`
- [x] `com/glisco/conjuring/items/CharmItem.java`
- [x] `com/glisco/conjuring/items/ConjurationEssence.java`
- [x] `com/glisco/conjuring/items/ConjuringFocus.java`
- [x] `com/glisco/conjuring/items/ConjuringItems.java`
- [x] `com/glisco/conjuring/items/ConjuringScepter.java`
- [x] `com/glisco/conjuring/items/DistilledSpiritItem.java`
- [x] `com/glisco/conjuring/items/EnchiridionItem.java`
- [x] `com/glisco/conjuring/items/GemItem.java`
- [x] `com/glisco/conjuring/items/PizzaItem.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/BlockCrawler.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/ChangeToolModePacket.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/CopycatPlayerDamageSource.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloyHatchet.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloyPickaxe.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloyScythe.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloyShovel.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloySword.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloyTool.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloyToolAbilities.java`
- [x] `com/glisco/conjuring/items/soul_alloy_tools/SoulAlloyToolMaterial.java`
- [x] `com/glisco/conjuring/items/SoulRod.java`
- [x] `com/glisco/conjuring/items/SuperiorConjuringScepter.java`
- [x] `com/glisco/conjuring/mixin/DispenserBehaviorMixin.java`
- [x] `com/glisco/conjuring/mixin/EnchantmentHelperMixin.java`
- [x] `com/glisco/conjuring/mixin/InGameHudMixin.java`
- [x] `com/glisco/conjuring/mixin/ItemAccessor.java`
- [x] `com/glisco/conjuring/mixin/ItemStackMixin.java`
- [x] `com/glisco/conjuring/mixin/LivingEntityMixin.java`
- [x] `com/glisco/conjuring/mixin/PlayerEntityMixin.java`
- [x] `com/glisco/conjuring/mixin/RawShapedRecipeDataAccessor.java`
- [x] `com/glisco/conjuring/mixin/WorldRendererInvoker.java`
- [x] `com/glisco/conjuring/util/ConjurerScreenHandler.java`
- [x] `com/glisco/conjuring/util/ConjuringParticleEvents.java`
- [x] `com/glisco/conjuring/util/CreateConjuringFocusCommand.java`
- [x] `com/glisco/conjuring/util/ExtractionRitualCriterion.java`
- [x] `com/glisco/conjuring/util/GemTinkeringCriterion.java`
- [x] `com/glisco/conjuring/util/SoulfireForgeScreenHandler.java`

## Dependencias externas
- [!] owo-lib (substituida por shims proprios em `com.glisco.conjuring.shim`)
- [x] Lavender -> GuideME (guia do Enchiridion portado para paginas Markdown do GuideME; dependencia `guideme` obrigatoria)
- [!] REI (compatibilidade opcional, arquivos em `compat/rei` excluidos do build)
- [!] Patchouli (compatibilidade opcional, arquivo em `compat/patchouli` excluido do build)

## Recursos
- [x] Converter metadados Fabric -> NeoForge (`neoforge.mods.toml`, `pack.mcmeta`, mixins)
- [x] Converter pastas de dados singulares (`advancement`, `loot_table`, `recipe`, `tags/block`, `tags/item`)
- [x] Converter JSONs de receitas/advancements/loot tables para formato 26.1
- [x] Adicionar modelos de item (`assets/conjuring/items/*.json`)
- [x] Portar guia do Enchiridion para GuideME (`assets/conjuring_resummoned/guides/conjuring_resummoned/enchiridion/**`) com 3 categorias, 19 entradas + indice, receitas e cenas de ritual
- [x] Mapear receitas customizadas (Soulfire Forge, Soul Weaving, Gem Tinkering) para blocos de receita do GuideME via `RecipeTypeMappingSupplier` e sincronizacao em `OnDatapackSyncEvent`
- [x] Remover recursos mortos de Lavender (`assets/conjuring_resummoned/lavender/**`)

## Testes
- [x] Compilar (`clean compileJava`) sem erros
- [x] Executar client sem erros criticos
- [x] Executar server sem erros criticos
- [x] Validar carregamento/compilacao das paginas do guia GuideME no client
- [x] Testes temporarios de GameTest (11/11): rituais de extracao/weaving/resummon, interacoes de blocos, remocao de pedestal, persistencia, Soulfire Forge, Gem Tinkerer, Conjurer e combate da Soul Alloy Sword; harness temporario removido do codigo e do jar final
- [x] Verificacao final limpa: `runServer` em mundo novo carregou (`Done`) sem `ERROR`/excecoes e encerrou via RCON com exit 0; `runClient` carregou ate a tela inicial sem `ERROR`/excecoes e fechou com exit 0
- [x] `build` final gerou `build/libs/conjuring_resummoned-1.0.0.jar` (413 entradas, sem classes de teste)

## Notas do porte
- `ConjuringConfigModel` (owo config) foi substituida por `ConjuringConfig` (NeoForge ModConfig) com as mesmas opcoes, faixas e chaves.
- Mixins Fabric foram substituidos por APIs/eventos NeoForge:
  - `DispenserBehaviorMixin` -> `Conjuring.FlintAndSteelDispenseBehavior` (acende Soulfire Forge em dispenser).
  - `EnchantmentHelperMixin`, `ItemAccessor`, `ItemStackMixin`, `LivingEntityMixin`, `PlayerEntityMixin` -> eventos em `SoulAlloyToolAbilities` + `ItemAttributeModifierEvent`.
  - `WorldRendererInvoker` -> `ExtractBlockOutlineRenderStateEvent` + `ShapeRenderer` em `ConjuringClient`.
  - `InGameHudMixin` -> layer extra em `RegisterGuiLayersEvent` (`ConjuringClient.registerGuiLayers`).
  - `RawShapedRecipeDataAccessor` -> nao mais necessario no formato de receitas 26.1.
- Metadados Fabric (`fabric.mod.json`, mixin config, access widener) removidos; registro via DeferredRegister/NeoForge.
- O Enchiridion foi portado de Lavender para GuideME: o guia estatico `conjuring_resummoned:enchiridion` e registrado em `compat/guideme/ConjuringGuides` (somente no client, pois o builder do GuideME carrega extensoes de renderizacao client-only), aberto por `EnchiridionItem.use`, e usa paginas Markdown com frontmatter de navegacao, `item_ids` e `categories`. Links, cores, keybinds, receitas, cenas de ritual (`<GameScene>`) e o preview do Gem Tinkerer foram convertidos para a sintaxe do GuideME.
- As receitas customizadas das tres maquinas sao exibidas no guia via `compat/guideme/ConjuringRecipeTypeMappings` (registrado por `META-INF/services/guideme.compiler.tags.RecipeTypeMappingSupplier`) e sincronizadas ao client pelo listener de `OnDatapackSyncEvent` em `Conjuring`.
- Compatibilidade com JEI adicionada em `compat/jei` (categorias Soulfire Forge, Soul Weaving e Gem Tinkering, catalisadores, area de clique e transferencia da Soulfire Forge).
- Compatibilidade com Jade adicionada em `compat/jade` (status/progresso das maquinas Conjurer, Soulfire Forge, Soul Weaver, Gem Tinkerer e Soul Funnel).
- JEI, Jade, GuideME e mezzconfig estao declarados em `build.gradle` como `implementation`; GuideME e dependencia obrigatoria `side="BOTH"` em `neoforge.mods.toml`, JEI e Jade sao opcionais.
- REI e Patchouli continuam marcados como `[!]` (inconclusivos): os arquivos originais dependem de APIs Fabric/Architectury sem porte NeoForge 26.1.2 disponivel no projeto; JEI cobre as receitas das maquinas no NeoForge.

## Compatibilidades adicionadas
- [x] JEI (`compat/jei/ConjuringJeiPlugin.java` e categorias das 3 maquinas)
- [x] Jade (`compat/jade/ConjuringJadePlugin.java`, provider e data provider)
- [x] GuideME (`compat/guideme/ConjuringGuides.java`, `ConjuringRecipeTypeMappings.java` e paginas do Enchiridion)
- [!] REI (inconclusivo, dependencia externa indisponivel)

## Porte para 26.2 (NeoForge 26.2.0.93 / Minecraft 26.2, versao 3.0.0-26.2)
- [x] Copiar/adaptar o codigo portado para `versions/26.2` com dependencias proprias (GuideME 9094891, JEI 9352384, Jade 8755115)
- [x] Ajustar APIs removidas/movidas na 26.2:
  - criterios/triggers: `net.minecraft.advancements.triggers.*` e predicados em `net.minecraft.advancements.predicates.*`
  - `EntityType.loadEntityRecursive(CompoundTag, ...)` usando `EntitySpawnRequest`
  - luz dos block entity renderers via `LightCoordsUtil.getLightCoords`
  - contorno AOE via `SubmitNodeCollector.submitShapeOutline` no novo `CustomBlockOutlineRenderer`
- [x] Compilar (`:versions:26.2:compileJava`) e gerar `conjuring_resummoned-3.0.0-26.2.jar` (413 entradas, sem classes de teste)
- [x] `runServer` em mundo novo carregou (`Done`) sem `ERROR`/excecoes e encerrou via RCON com `BUILD SUCCESSFUL`
- [x] `runClient` carregou ate a tela inicial/entrou em mundo singleplayer sem `ERROR`/excecoes e fechou limpo (`BUILD SUCCESSFUL`)
- [!] REI e Patchouli continuam inconclusivos tambem na 26.2 (sem equivalentes NeoForge 26.2 disponiveis)

## Porte para 26.3 (NeoForge 26.3.0.103 / Minecraft 26.3, versao 4.0.0-26.3)
- [x] Copiar/adaptar o codigo portado para `versions/26.3` com dependencias proprias (GuideME 9397723, JEI 9575423, Jade 9042207)
- [x] Ajustar APIs removidas/movidas na 26.3:
  - ferramentas data-driven: `AxeItem`/`ShovelItem`/`HoeItem`/`PickaxeItem`/`SwordItem` removidos; Soul Alloy Hatchet/Shovel/Scythe passam a usar `Item` + `Item.Properties.axe/shovel/hoe` (Pickaxe/Sword ja usavam `.pickaxe`/`.sword`)
  - blocos: removidas as sobreposicoes de `codec()`/`simpleCodec` de `Block`/`BlockBehaviour` em Blackstone Pedestal, Soul Funnel, Conjurer, Gem Tinkerer, Soulfire Forge e Soul Weaver
  - renderizacao: `PoseStack.mulPose(Quaternionf)` substituido por `rotateDegrees(Axis, float)` nos 5 block entity renderers
  - input: `org.lwjgl.glfw.GLFW` removido; keybind usa `InputConstants.KEY_LALT`
  - inventario: `placeItemBackInInventory` exige `Prediction.SERVER_ONLY` (Gem Tinkerer e comando de foco)
  - config: `ModConfig.Type.COMMON` removido; `ConjuringConfig` registrada como `ModConfig.Type.LOCAL`
  - criterios: `ContextAwarePredicate`/`EntityPredicate.ADVANCEMENT_CODEC` removidos; condicoes usam `Holder<LootItemCondition>` + `LootItemCondition.CODEC`
- [x] Compilar (`:versions:26.3:compileJava`) e gerar `conjuring_resummoned-4.0.0-26.3.jar` (413 entradas, sem classes de teste)
- [x] `runServer` em mundo novo carregou (`Done`) sem `ERROR`/excecoes e encerrou via RCON com `BUILD SUCCESSFUL`
- [x] `runClient` carregou e entrou em mundo singleplayer sem `ERROR`/excecoes do mod e fechou limpo (`BUILD SUCCESSFUL`, sem crash reports)
- [!] REI e Patchouli continuam inconclusivos tambem na 26.3 (sem equivalentes NeoForge 26.3 disponiveis)

## Porte para 26.4 (NeoForge 26.4.0.34-beta / Minecraft 26.4, versao 5.0.0-26.4)
- [x] Copiar/adaptar o codigo portado para `versions/26.4` com dependencias proprias (GuideME 10245313, JEI 32.5.0.18, Jade 26.4.3+neoforge, mezzconfig 0.7.3)
- [x] Ajustar APIs removidas/movidas na 26.4:
  - sons de bloco: `SoundType` removido; blocos usam chaves de `BlockSoundSets` (`BlockSoundSets.METAL`/`STONE`) e `SoundEvents.SOUL_SAND.placeSound()`
  - renderizacao de GUI: telas usam `GuiPipeline` (`CROSSHAIR`, `TEXTURED`) e `GuiGraphicsExtractor.blit/blitSprite`, sobrescrevendo apenas `extractBackground(GuiGraphicsExtractor)`
  - HUD: camada de foco registrada com `RegisterHudLayersEvent.wrapLayer(VanillaHudLayers.CROSSHAIR, ...)` usando `GuiPipeline.CROSSHAIR`
  - registries de client: `DependentDeferredRegister` para menu screens, block entity renderers, entity renderers e `ConditionalItemModelProperty` em `ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE` (`has_soul`, `is_sandwich`, `is_brinsa`), chamado apenas no client em `ConjuringClient.register`
  - slots: `ValidatingSlot` usa `Slot.Section` (`CONTAINER` no Conjurer, `INPUT` nos 3x3 da Soulfire Forge e `RESULT` na saida)
  - block entities: `getUpdateTag(HolderGetter.Provider)` e `saveCustomOnly(HolderGetter.Provider)`
  - comandos: `CreateConjuringFocusCommand` usa `BooleanArgument.bool()/getBool()` e `ResourceArgument.resource(Registries.ENTITY_TYPE)` com `SuggestSummonableEntities`
  - mineracao: `Tags.BlockItems.ORES.block()` no lugar de `Tags.Blocks.ORES`
  - dispenser: comportamento data-driven `SoulfireForgeIgniteDispenseBehavior` registrado em `Registries.DISPENSE_BEHAVIOR_TYPE` (`conjuring_resummoned:soulfire_forge_ignite`) e aplicado a `Items.FLINT_AND_STEEL` via `ModifyDefaultComponentsEvent` (`DataComponents.DISPENSE_BEHAVIOR`)
- [x] Compilar (`:versions:26.4:compileJava`) e gerar `conjuring_resummoned-5.0.0-26.4.jar` (413 entradas, sem classes de teste)
- [x] `runServer` em mundo novo carregou (`Done`) sem `ERROR`/excecoes e encerrou via RCON com `BUILD SUCCESSFUL`
- [x] `runClient` carregou e entrou em mundo singleplayer sem `ERROR`/excecoes do mod e fechou limpo (`BUILD SUCCESSFUL`, sem crash reports), com Conjurer e Soulfire Forge abrindo e renderizando corretamente
- [!] REI e Patchouli continuam inconclusivos tambem na 26.4 (sem equivalentes NeoForge 26.4 disponiveis)

## Porte para 26.4.1 (NeoForge 26.4.1.5-beta / Minecraft 26.4.1, versao 6.0.0-26.4.1)
- [x] Copiar/adaptar o codigo portado para `versions/26.4.1` com dependencias proprias (GuideME 10245313, JEI 10467788, Jade 10398159, mezzconfig 10459390)
- [x] Ajustar APIs removidas/movidas na 26.4.1:
  - `ValidatingSlot` restaurado para `Slot.Section` (ajuste local que estava com `Section` sem qualificacao)
  - dependencia do GuideME adicionada em `versions/26.4.1/build.gradle` (GuideME 26.4.1-alpha)
  - demais APIs (GUI `GuiPipeline`, `BlockSoundSets`, `DependentDeferredRegister`, `Slot.Section`, block entities, comandos, `Tags.BlockItems.ORES` e dispenser data-driven) compilaram sem alteracoes adicionais
- [x] Compilar (`:versions:26.4.1:compileJava`) e gerar `conjuring_resummoned-6.0.0-26.4.1.jar` (413 entradas, sem classes de teste)
- [x] `runServer` em mundo novo carregou (`Done`) sem `ERROR`/excecoes e encerrou via RCON com `BUILD SUCCESSFUL`
- [x] `runClient` carregou e entrou em mundo singleplayer sem `ERROR`/excecoes do mod e fechou limpo (`BUILD SUCCESSFUL`, sem crash reports), com Conjurer e Soulfire Forge abrindo e renderizando corretamente
- [!] REI e Patchouli continuam inconclusivos tambem na 26.4.1 (sem equivalentes NeoForge 26.4.1 disponiveis)
