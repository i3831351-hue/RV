package com.example.examplemod;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

@Mod("examplemod")
public class ExampleMod
{
    public static KeyBinding openMenuKey;
    public static boolean hudEnabled = true;

    public ExampleMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::doClientStuff);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void doClientStuff(final FMLClientSetupEvent event) {
        openMenuKey = new KeyBinding("Open Visuals Menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "MyVisuals");
        ClientRegistry.registerKeyBinding(openMenuKey);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (openMenuKey.isPressed()) {
            Minecraft.getInstance().displayGuiScreen(new VisualsMenu());
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (!hudEnabled) return;
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        MatrixStack ms = event.getMatrixStack();
        String xyz = String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        String fps = "FPS: " + mc.getFps();

        mc.font.draw(ms, xyz, 5, 5, 0xFFFFFF);
        mc.font.draw(ms, fps, 5, 20, 0xFFFF00);
    }

    public static class VisualsMenu extends Screen {
        public VisualsMenu() {
            super(new StringTextComponent("Visuals Menu"));
        }

        @Override
        protected void init() {
            super.init();
            this.addButton(new Button(this.width / 2 - 60, this.height / 2 - 10, 120, 20, 
                new StringTextComponent("HUD: " + (hudEnabled ? "ON" : "OFF")), 
                button -> {
                    hudEnabled = !hudEnabled;
                    button.setMessage(new StringTextComponent("HUD: " + (hudEnabled ? "ON" : "OFF")));
                }));
        }

        @Override
        public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
            this.fill(0, 0, this.width, this.height, 0x80000000); 
            drawCenteredString(matrixStack, this.font, "My Visuals Menu", this.width / 2, 20, 0xFFFFFF);
            super.render(matrixStack, mouseX, mouseY, partialTicks);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
          }
