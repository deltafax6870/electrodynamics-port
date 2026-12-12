package electrodynamics.client;

import java.util.ArrayList;
import java.util.List;

import electrodynamics.Electrodynamics;
import electrodynamics.client.event.guipost.HandlerArmorData;
import electrodynamics.client.event.guipost.HandlerRailgunTemperature;
import electrodynamics.client.event.levelstage.HandlerMarkerLines;
import electrodynamics.client.event.levelstage.HandlerQuarryArm;
import electrodynamics.client.event.levelstage.HandlerSeismicScanner;
import electrodynamics.client.keys.event.HandlerModeSwitchJetpack;
import electrodynamics.client.keys.event.HandlerModeSwitchServoLegs;
import electrodynamics.client.keys.event.HandlerSwapBattery;
import electrodynamics.client.keys.event.HandlerToggleNVGoggles;
import electrodynamics.client.keys.event.HandlerToggleServoLegs;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import voltaic.client.event.AbstractKeyPressHandler;
import voltaic.client.event.AbstractLevelStageHandler;
import voltaic.client.event.AbstractPostGuiOverlayHandler;

@EventBusSubscriber(modid = Electrodynamics.ID, value = { Dist.CLIENT })
public class ElectrodynamicsClientEvents {

    private static final List<AbstractKeyPressHandler> KEY_PRESS_HANDLERS = new ArrayList<>();
    private static final List<AbstractLevelStageHandler> LEVEL_STAGE_RENDER_HANDLERS = new ArrayList<>();
    private static final List<AbstractPostGuiOverlayHandler> POST_GUI_OVERLAY_HANDLERS = new ArrayList<>();

    public static void init() {
	KEY_PRESS_HANDLERS.add(new HandlerToggleNVGoggles());
	KEY_PRESS_HANDLERS.add(new HandlerToggleServoLegs());
	KEY_PRESS_HANDLERS.add(new HandlerModeSwitchServoLegs());
	KEY_PRESS_HANDLERS.add(new HandlerModeSwitchJetpack());
	KEY_PRESS_HANDLERS.add(new HandlerSwapBattery());

	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerQuarryArm.INSTANCE);
	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerMarkerLines.INSTANCE);
	LEVEL_STAGE_RENDER_HANDLERS.add(HandlerSeismicScanner.INSTANCE);

	POST_GUI_OVERLAY_HANDLERS.add(new HandlerRailgunTemperature());
	POST_GUI_OVERLAY_HANDLERS.add(new HandlerArmorData());
	// POST_GUI_OVERLAY_HANDLERS.add(new HandlerJetpackMode());
    }

    @SubscribeEvent
    public static void handlerGuiOverlays(RenderGuiEvent.Post event) {
	POST_GUI_OVERLAY_HANDLERS.forEach(handler -> handler.renderToScreen(event.getGuiGraphics(),
		event.getPartialTick(), Minecraft.getInstance()));
    }

    private static final net.minecraft.util.context.ContextKey<voltaic.client.render.nativebridge.NativeRenderBuffers.Snapshot> LEVEL_GEOMETRY =
            new net.minecraft.util.context.ContextKey<>(Electrodynamics.rl("level_geometry"));

    @SubscribeEvent
    public static void extractLevelGeometry(net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent event) {
        var capture=new voltaic.client.render.nativebridge.NativeRenderBuffers();
        electrodynamics.client.render.NativeLevelGeometry.begin(capture);
        try {
            for(var handler:LEVEL_STAGE_RENDER_HANDLERS)if(handler.shouldRender()) {
                handler.render(event.getCamera(),event.getFrustum(),event.getLevelRenderer(),new com.mojang.blaze3d.vertex.PoseStack(),
                        new org.joml.Matrix4f(),Minecraft.getInstance(),event.getRenderTick(),event.getDeltaTracker());
            }
            event.getRenderState().setRenderData(LEVEL_GEOMETRY,capture.freeze());
        } finally {electrodynamics.client.render.NativeLevelGeometry.end();}
    }

    @SubscribeEvent
    public static void submitLevelGeometry(net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent event) {
        var snapshot=event.getLevelRenderState().getRenderData(LEVEL_GEOMETRY);
        if(snapshot!=null)snapshot.submit(event.getPoseStack(),event.getSubmitNodeCollector());
    }

    @SubscribeEvent
    public static void wipeRenderHashes(ClientPlayerNetworkEvent.LoggingOut event) {
	Player player = event.getPlayer();
	if (player != null) {
	    LEVEL_STAGE_RENDER_HANDLERS.forEach(AbstractLevelStageHandler::clear);
	}
    }

    @SubscribeEvent
    public static void handleKeyPress(Key event) {
	KEY_PRESS_HANDLERS.forEach(handler -> handler.handler(event, Minecraft.getInstance()));
    }

}
