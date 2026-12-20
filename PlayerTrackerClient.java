package com.example.playertracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class PlayerTrackerClient implements ClientModInitializer {
 private static KeyBinding toggleKey;
 private static boolean visible=false;
 private static final double MIN_DISTANCE=1000.0;
 public void onInitializeClient() {
  toggleKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.playertracker.toggle",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,"category.playertracker"));
  ClientTickEvents.END_CLIENT_TICK.register(client->{while(toggleKey.wasPressed()) visible=!visible;});
  HudRenderCallback.EVENT.register((ctx,tick)->{if(visible) render(ctx,MinecraftClient.getInstance());});
 }
 private static void render(DrawContext ctx,MinecraftClient mc) {
  if(mc.player==null||mc.world==null)return;
  List<PlayerEntity> list=new ArrayList<>();
  for(PlayerEntity p:mc.world.getPlayers()) if(p!=mc.player && p.squaredDistanceTo(mc.player)>=MIN_DISTANCE*MIN_DISTANCE) list.add(p);
  list.sort(Comparator.comparing(p->p.getName().getString()));
  int x=12,y=12,w=340,row=62,n=Math.min(list.size(),12),h=58+n*row;
  ctx.fill(x,y,x+w,y+h,0xE5101420); ctx.drawBorder(x,y,w,h,0xFF68758C);
  ctx.drawText(mc.textRenderer,Text.literal("PLAYER TRACKER - RTP").formatted(Formatting.AQUA,Formatting.BOLD),x+10,y+7,0xFFFFFFFF,false);
  ctx.drawText(mc.textRenderer,Text.literal("Players at least 1000 blocks from you").formatted(Formatting.GRAY),x+10,y+20,0xFFFFFFFF,false);
  if(n==0)ctx.drawText(mc.textRenderer,Text.literal("No matching players currently sent by server.").formatted(Formatting.GRAY),x+10,y+43,0xFFFFFFFF,false);
  int ry=y+39;
  for(int i=0;i<n;i++){
   PlayerEntity p=list.get(i); ctx.fill(x+6,ry,x+w-6,ry+row-4,0x553A465B);
   ctx.drawText(mc.textRenderer,p.getName().copy().formatted(Formatting.YELLOW),x+12,ry+3,0xFFFFFFFF,false);
   ctx.drawText(mc.textRenderer,Text.literal("Main: "+item(p.getMainHandStack())+" | Off: "+item(p.getOffHandStack())),x+12,ry+16,0xFFE6E6E6,false);
   String[] labels={"Boots","Leggings","Chest","Helmet"};
   for(int a=0;a<4;a++)ctx.drawText(mc.textRenderer,Text.literal(labels[a]+": "+item(p.getInventory().getArmorStack(a))),x+12+(a%2)*155,ry+30+(a/2)*10,0xFFB8C6D9,false);
   ry+=row;
  }
  ctx.drawText(mc.textRenderer,Text.literal("RSHIFT: close").formatted(Formatting.DARK_GRAY),x+10,y+h-13,0xFFFFFFFF,false);
 }
 private static String item(ItemStack s){return s==null||s.isEmpty()?"-":Registries.ITEM.getId(s.getItem()).toString();}
}
