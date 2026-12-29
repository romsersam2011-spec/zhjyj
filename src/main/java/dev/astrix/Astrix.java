package dev.astrix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Astrix implements ClientModInitializer {
    public static long lastHit;
    public static KeyBinding zoomKey;
    private static LivingEntity victim;
    private int age;
    private boolean wasGround = true, leftFoot;
    private Vec3d last;
    private double walked;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.astrix.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("astrix", "main"))));
        HudElementRegistry.addLast(Identifier.of("astrix", "hud"), Hud::render);
        // свой крестик заменяет ванильный
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (ctx, tick) -> {
            if (!Config.on("Crosshair")) vanilla.render(ctx, tick);
        });
        // своя панель эффектов заменяет ванильные значки
        HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (ctx, tick) -> {
            if (!Config.on("Potion Status")) vanilla.render(ctx, tick);
        });
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.of("astrix", "hotbar"), Hud::hotbar);
        HudElementRegistry.replaceElement(VanillaHudElements.HEALTH_BAR, vanilla -> (ctx, tick) -> {
            if (!Hearts.render(ctx)) vanilla.render(ctx, tick);
        });
        InventoryDoll.register();
        WorldEffects.register();
        FreeLook.key = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.astrix.freelook",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, menu.getCategory()));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.astrix.zoom",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, menu.getCategory()));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && !player.isSpectator() && entity instanceof LivingEntity) {
                lastHit = System.currentTimeMillis();
                victim = (LivingEntity) entity;
                Combat.hit(player, (LivingEntity) entity);
                if (Config.on("Hit Sound")) player.playSound(sound(), .6f, 1);
                if (Config.on("Hit Particles")) Fx.hit((LivingEntity) entity);
                if (Config.on("Hit Impact")) Fx.impact((LivingEntity) entity, player.getEyePos());
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TitleMenu.replaceVanilla(client);
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            if (client.world == null || client.player == null || client.isPaused()) return;
            age++;
            FreeLook.tick(client);
            fullBright(client);
            world(client);
            Notifications.tick(client);
            Combat.tick(client);
            // прячем ванильную чёрную рамку, пока рисуем свою
            client.gameRenderer.setBlockOutlineEnabled(!Config.on("Block Outline"));
            effects(client);
        });
    }

    /** Ночное зрение только на клиенте; настоящий эффект от зелья не трогаем. */
    private static void fullBright(MinecraftClient mc) {
        var now = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        boolean ours = now != null && now.isInfinite() && !now.shouldShowIcon();
        if (Config.on("FullBright")) {
            if (now == null) mc.player.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.NIGHT_VISION, -1, 0, false, false, false));
        } else if (ours) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }

    private static SoundEvent sound() {
        return switch (Config.opt(Module.SOUND)) {
            case 1 -> SoundEvents.ENTITY_ARROW_HIT_PLAYER;
            case 2 -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
            case 3 -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
            default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
        };
    }

    private void world(MinecraftClient mc) {
        if (Config.on("Time Changer")) {
            long[] times = {0, 6000, 12500, 18000};
            mc.world.setTime(mc.world.getTime(), times[Config.opt(Module.TIME)], false);
        }
        if (Config.on("No Weather")) {
            mc.world.setRainGradient(0);
            mc.world.setThunderGradient(0);
        }
        if (victim == null) return;
        if (System.currentTimeMillis() - lastHit > 3000) victim = null;
        else if (victim.isDead()) {
            if (Config.on("Kill Effect")) Fx.kill(victim);
            victim = null;
        }
    }

    private void effects(MinecraftClient mc) {
        var p = mc.player;
        boolean ground = p.isOnGround();
        if (!p.isInvisible() && !p.isSpectator()) {
            Vec3d pos = new Vec3d(p.getX(), p.getY(), p.getZ());
            if (last == null || last.squaredDistanceTo(pos) > 25) last = pos;
            double dx = pos.x - last.x, dz = pos.z - last.z, step = Math.sqrt(dx * dx + dz * dz);
            boolean moving = step > 0.02;
            boolean sprintOnly = Config.opt(Module.TRAIL_MODE) == 1;
            if (Config.on("Walk Trail") && moving && (!sprintOnly || p.isSprinting())) {
                int shape = Config.opt(Module.TRAIL_SHAPE), color = Config.color(Module.TRAIL_COLOR);
                if (shape == 4) Fx.ribbon(pos.add(0, .1, 0), last.add(0, .1, 0), color);
                else if (shape == 3) {
                    walked += step;
                    if (ground && walked > .65) {
                        walked = 0;
                        leftFoot = !leftFoot;
                        Fx.footprint(pos, p.getYaw(), leftFoot, color);
                    }
                } else if (ground && age % 2 == 0) Fx.trail(p, age);
            }
            last = pos;
            if (Config.on("Jump Circle") && ground != wasGround && !p.getAbilities().flying) {
                Fx.jump(p.getX(), p.getY() + .05, p.getZ());
            }
        }
        wasGround = ground;
    }
}
