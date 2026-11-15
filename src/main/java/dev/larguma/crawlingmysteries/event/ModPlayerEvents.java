package dev.larguma.crawlingmysteries.event;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import dev.larguma.crawlingmysteries.CrawlingMysteries;
import dev.larguma.crawlingmysteries.data.ModDataAttachments;
import dev.larguma.crawlingmysteries.data.ModDataComponents;
import dev.larguma.crawlingmysteries.data.custom.HorseshoeDataComponent;
import dev.larguma.crawlingmysteries.item.ModItems;
import dev.larguma.crawlingmysteries.item.helper.ItemDataHelper;
import dev.larguma.crawlingmysteries.item.helper.ItemHelper;
import dev.larguma.crawlingmysteries.networking.packet.TavernMusicPacket;
import dev.larguma.crawlingmysteries.recipe.GrindstoneGrindRecipe;
import dev.larguma.crawlingmysteries.recipe.GrindstoneGrindRecipeInput;
import dev.larguma.crawlingmysteries.recipe.ModRecipes;
import dev.larguma.crawlingmysteries.spell.SpellCooldownManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = CrawlingMysteries.MOD_ID)
public class ModPlayerEvents {

  private static final ResourceLocation TAVERN_LOCATION = ResourceLocation
      .fromNamespaceAndPath(CrawlingMysteries.MOD_ID, "tavern");
  private static final TagKey<Structure> TAVERN_TAG = TagKey.create(Registries.STRUCTURE, TAVERN_LOCATION);
  private static final Map<UUID, Boolean> insideTavernMap = new HashMap<>();

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post event) {
    if (event.getEntity().level().isClientSide) {
      return;
    }

    ServerPlayer player = (ServerPlayer) event.getEntity();
    if (player.tickCount % 20 != 0) {
      return;
    }

    boolean insideTavern = player.serverLevel().structureManager()
        .getStructureWithPieceAt(player.blockPosition(), TAVERN_TAG).isValid();

    if (Boolean.TRUE.equals(insideTavernMap.getOrDefault(player.getUUID(), false)) != insideTavern) {
      insideTavernMap.put(player.getUUID(), insideTavern);
      PacketDistributor.sendToPlayer(player, new TavernMusicPacket(insideTavern));
    }

    checkSentientIntroductions(player);
  }

  private static void checkSentientIntroductions(ServerPlayer player) {
    for (ItemStack stack : player.getInventory().items) {
      if (!stack.isEmpty() && ItemDataHelper.isSentient(stack)) {
        ItemDataHelper.introduce(stack, player);
      }
    }
    for (ItemStack stack : player.getInventory().offhand) {
      if (!stack.isEmpty() && ItemDataHelper.isSentient(stack)) {
        ItemDataHelper.introduce(stack, player);
      }
    }
  }

  @SubscribeEvent
  public static void onShieldBlock(LivingShieldBlockEvent event) {
    LivingEntity blocker = event.getEntity();
    if (blocker.level().isClientSide()) {
      return;
    }

    ItemStack shield = blocker.getUseItem();
    if (shield.isEmpty() || !shield.is(Items.SHIELD) || !ItemDataHelper.isSentient(shield)) {
      return;
    }

    if (blocker.getTicksUsingItem() <= 15) {
      triggerShieldParry(blocker, event.getDamageSource());
    }
  }

  private static void triggerShieldParry(LivingEntity blocker, DamageSource damageSource) {
    Level level = blocker.level();
    if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
      return;
    }

    Entity directEntity = damageSource.getDirectEntity();
    Entity trueSource = damageSource.getEntity();

    if (directEntity instanceof Projectile projectile) {
      Vec3 motion = projectile.getDeltaMovement();
      projectile.setDeltaMovement(motion.scale(-1.2));
      projectile.setOwner(blocker);
      projectile.hurtMarked = true;
    }

    if (trueSource instanceof LivingEntity attacker && attacker != blocker) {
      attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6, false, true, true));

      attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1, false, true, true));
      attacker.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, true, true));

      if (attacker instanceof Mob mob) {
        mob.setTarget(null);
        mob.getNavigation().stop();
      }

      Vec3 diff = attacker.position().subtract(blocker.position());
      double dist = diff.horizontalDistance();
      Vec3 push = dist > 0.001 ? new Vec3(diff.x / dist * 0.7, 0.25, diff.z / dist * 0.7) : new Vec3(0, 0.3, 0);
      attacker.setDeltaMovement(attacker.getDeltaMovement().add(push));
      attacker.hasImpulse = true;

      attacker.igniteForSeconds(2);
    }

    // Soulfire flash
    Vec3 look = blocker.getLookAngle();
    Vec3 center = blocker.getEyePosition().add(look.scale(0.8));

    serverLevel.sendParticles(ParticleTypes.FLASH, center.x, center.y - 0.2, center.z, 2, 0.0, 0.0, 0.0, 0.0);
    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y - 0.2, center.z, 25, 0.25, 0.25, 0.25,
        0.08);
    serverLevel.sendParticles(ParticleTypes.SOUL, center.x, center.y - 0.2, center.z, 12, 0.2, 0.2, 0.2, 0.04);
    serverLevel.sendParticles(ParticleTypes.SMOKE, center.x, center.y - 0.2, center.z, 10, 0.2, 0.2, 0.2, 0.02);

    level.playSound(null, blocker.getX(), blocker.getY(), blocker.getZ(),
        SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.2F, 1.6F);
    level.playSound(null, blocker.getX(), blocker.getY(), blocker.getZ(),
        SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.2F, 1.2F);
    level.playSound(null, blocker.getX(), blocker.getY(), blocker.getZ(),
        SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8F, 1.5F);
  }

  @SubscribeEvent
  public static void playerLogin(PlayerLoggedInEvent event) {
    Player player = event.getEntity();
    if (player.level().isClientSide()) {
      return;
    }

    if (Boolean.FALSE.equals(player.getData(ModDataAttachments.STARTER_RECEIVED))) {
      player.getInventory().add(new ItemStack(ModItems.CRYPTIC_EYE.get()));
      player.setData(ModDataAttachments.STARTER_RECEIVED, true);
    }

    SpellCooldownManager.syncAllCooldownsToClient((ServerPlayer) player);
  }

  @SubscribeEvent
  public static void playerLogout(PlayerLoggedOutEvent event) {
    insideTavernMap.remove(event.getEntity().getUUID());
  }

  @SubscribeEvent
  public static void playerRespawn(PlayerRespawnEvent event) {
    Player player = event.getEntity();
    if (player.level().isClientSide()) {
      return;
    }

    if (!event.isEndConquered()) {
      SpellCooldownManager.clearAllCooldowns((ServerPlayer) player);
    }
    SpellCooldownManager.syncAllCooldownsToClient((ServerPlayer) player);
  }

  @SubscribeEvent
  public static void playerChangedDimension(PlayerChangedDimensionEvent event) {
    Player player = event.getEntity();
    if (player.level().isClientSide()) {
      return;
    }

    SpellCooldownManager.syncAllCooldownsToClient((ServerPlayer) player);
  }

  @SubscribeEvent
  public static void onLivingDamage(LivingDamageEvent.Pre event) {
    if (!(event.getEntity() instanceof Player player)) {
      return;
    }

    if (!event.getSource().is(DamageTypeTags.IS_FALL)) {
      return;
    }

    ItemStack horseshoe = ItemHelper.findEquippedTrinket(player, ModItems.LUCKY_HORSESHOE.get());
    if (horseshoe.isEmpty()) {
      return;
    }

    HorseshoeDataComponent component = horseshoe.get(ModDataComponents.HORSESHOE_TIER.get());

    float reduction = component.getFallReduction();

    if (reduction < 1.0F) {
      if (player.getRandom().nextFloat() < reduction) {
        event.setNewDamage(0);
      }
    } else {
      event.setNewDamage(0);
    }
  }

  @SubscribeEvent
  public static void onLivingFall(LivingFallEvent event) {
    if (!(event.getEntity() instanceof Player player)) {
      return;
    }

    if (player.level().isClientSide) {
      return;
    }

    ItemStack horseshoe = ItemHelper.findEquippedTrinket(player, ModItems.LUCKY_HORSESHOE.get());
    if (horseshoe.isEmpty() || !ItemDataHelper.isSentient(horseshoe)) {
      return;
    }

    if (event.getDistance() >= 3.0F) {
      triggerHorseshoeShockwave(player, horseshoe, event.getDistance());
    }
  }

  private static void triggerHorseshoeShockwave(Player player, ItemStack horseshoe, float distance) {
    Level level = player.level();
    if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
      return;
    }

    HorseshoeDataComponent component = horseshoe.get(ModDataComponents.HORSESHOE_TIER.get());
    int tier = component != null ? component.tier() : 1;

    player
        .addEffect(new MobEffectInstance(MobEffects.LUCK, 200 + tier * 100, Math.min(2, tier - 1), false, true, true));

    double radius = 3.0 + tier * 0.75;
    float shockDamage = Math.min(20.0F, (distance - 2.0F) * 1.5F + tier * 2.0F);

    // ring of clouds and explosion poof
    for (int i = 0; i < 36; i++) {
      double angle = Math.toRadians(i * 10.0);
      double rx = Math.cos(angle) * (radius * 0.8);
      double rz = Math.sin(angle) * (radius * 0.8);
      serverLevel.sendParticles(ParticleTypes.CLOUD,
          player.getX() + rx, player.getY() + 0.1, player.getZ() + rz,
          1, rx * 0.1, 0.05, rz * 0.1, 0.05);
    }
    serverLevel.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.2, player.getZ(), 2, 0.2, 0.1,
        0.2, 0.0);

    level.playSound(null, player.getX(), player.getY(), player.getZ(),
        SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.7F, 1.4F);

    List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
        player.getBoundingBox().inflate(radius, 2.0, radius),
        e -> e != player && e.isAlive() && !player.isAlliedTo(e));

    DamageSource damageSource = level.damageSources().playerAttack(player);
    for (LivingEntity target : targets) {
      Vec3 diff = target.position().subtract(player.position());
      double dist = diff.horizontalDistance();
      if (dist <= radius) {
        Vec3 knockbackDir = dist > 0.001 ? new Vec3(diff.x / dist, 0.4, diff.z / dist) : new Vec3(0, 0.5, 0);
        target.hurt(damageSource, shockDamage);
        target.setDeltaMovement(target.getDeltaMovement().add(knockbackDir.scale(0.8 + tier * 0.2)));
        target.hasImpulse = true;
      }
    }
  }

  @SubscribeEvent
  public static void onGrindstoneInteract(RightClickBlock event) {
    Level level = event.getLevel();
    BlockPos pos = event.getPos();

    if (!level.getBlockState(pos).is(Blocks.GRINDSTONE)) {
      return;
    }

    ItemStack heldItem = event.getItemStack();
    GrindstoneGrindRecipeInput recipeInput = new GrindstoneGrindRecipeInput(heldItem);

    Optional<RecipeHolder<GrindstoneGrindRecipe>> recipeOpt = level.getRecipeManager()
        .getRecipeFor(ModRecipes.GRINDSTONE_GRIND_TYPE.get(), recipeInput, level);

    if (recipeOpt.isEmpty()) {
      return;
    }

    GrindstoneGrindRecipe recipe = recipeOpt.get().value();

    event.setCanceled(true);
    event.setCancellationResult(InteractionResult.SUCCESS);

    if (!level.isClientSide) {
      level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);

      if (!event.getEntity().isCreative()) {
        heldItem.shrink(1);
      }

      if (level.random.nextFloat() < recipe.getSuccessChance()) {
        ItemHelper.spawnItemAboveBlock(level, pos, recipe.getSuccessOutput().copy());
        ((ServerLevel) level).sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5,
            pos.getZ() + 0.5, 5, 0.2, 0.2, 0.2, 0.0);
      } else {
        ItemHelper.spawnItemAboveBlock(level, pos, recipe.getFailureOutput().copy());
        level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F);
        ((ServerLevel) level).sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
            5, 0.2, 0.2, 0.2, 0.0);
      }
    } else {
      event.getEntity().swing(event.getHand());
    }
  }
}
