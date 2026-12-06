package eclipse.ui;

import arc.*;
import arc.files.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.*;
import mindustry.*;
import mindustry.graphics.*;
import mindustry.mod.Mods.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * The startup loading screen in ECLIPSE's look, from the moment ECLIPSE itself is loaded (the first moments, before
 * mods load, stay the game's own): the logo, a thin gold progress bar under it, and the eclipse forming as loading
 * goes on. The eclipse is the baked animation from the source .blend: a background with the sun, corona, prominences
 * and stars (no moon), and the moon sprite moving over the sun as the progress advances. The menu's intro then goes on
 * from the ring: the corona, the menu fading in.
 * <p>
 * It takes the place of the game's load renderer (a private field of the launcher); off with the ECLIPSE menu
 * backdrop, and back to the game's own screen if anything fails.
 */
public class EclipseLoading extends LoadRenderer{
    /** Set once this screen has drawn: the menu's intro goes on from where it ended. */
    static boolean drawn;

    /** The moon's screen path in the 1920x1080 render, normalized and measured from the bottom. */
    static final float moonStartX = 0.1773f, moonStartY = 0.2608f;
    static final float moonEndX = 0.7659f, moonEndY = 0.6551f;
    static final float moonStartR = 183.7f, moonEndR = 192.6f;
    /** The moon disc's radius as a fraction of the 512 px sprite: 184 / 512. */
    static final float moonSpriteR = 184f / 512f;

    @Nullable TextureRegion logo, glow, backdrop, moon;
    /** Frames spent looking for the mod's files: ECLIPSE joins the game's mod list a little after this screen starts. */
    int logoTries;
    float progress;
    boolean failed;

    /** Swaps the game's loading screen for this one. Call from the mod's constructor (during loading, off the render thread). */
    public static void install(){
        if(headless) return;
        Core.app.post(() -> {
            try{
                if(!EclipseSettings.menuBackdrop.on()) return;
                ApplicationListener launcher = Core.app.getListeners().find(l -> l instanceof ClientLauncher);
                if(launcher == null) return;
                LoadRenderer old = Reflect.get(ClientLauncher.class, launcher, "loader");
                if(old == null) return; //loading is already done
                Reflect.set(ClientLauncher.class, launcher, "loader", new EclipseLoading());
                old.dispose();
            }catch(Throwable e){
                Log.err("[ECLIPSE] loading screen: keeping the game's", e);
            }
        });
    }

    static @Nullable TextureRegion region(Fi file, Texture.TextureFilter filter){
        if(!file.exists()) return null;
        Texture t = new Texture(file);
        t.setFilter(filter);
        return new TextureRegion(t);
    }

    static @Nullable TextureRegion region(Fi file){
        return region(file, Texture.TextureFilter.nearest);
    }

    static Fi loadingFile(LoadedMod mod, String name){
        //ZipFi child() does not resolve slashes; walk the directories one by one
        return mod.root.child("sprites").child("loading").child(name);
    }

    @Override
    public void draw(){
        if(failed){
            super.draw();
            return;
        }
        try{
            float w = Core.graphics.getWidth(), h = Core.graphics.getHeight(), px = Scl.scl(1f);
            progress += (Core.assets.getProgress() - progress) * 0.12f;
            if((logo == null || backdrop == null) && logoTries++ < 1200){
                LoadedMod mod = EclipseMod.loaded();
                if(mod != null){
                    if(logo == null) logo = region(mod.root.child("sprites").child("logo.png"));
                    if(glow == null) glow = region(mod.root.child("sprites").child("logo-glow.png"));
                    if(backdrop == null) backdrop = region(loadingFile(mod, "eclipse-bg.png"), Texture.TextureFilter.linear);
                    if(moon == null) moon = region(loadingFile(mod, "eclipse-moon.png"), Texture.TextureFilter.linear);
                    logoTries = 1200;
                    if(backdrop == null || moon == null) throw new ArcRuntimeException("missing loading eclipse assets");
                }
            }
            Core.graphics.clear(background);
            Draw.proj(0f, 0f, w, h);
            if(backdrop != null && moon != null){
                drawEclipse(backdrop, moon, progress, w, h);
                drawn = true;
            }
            float aspect = logo == null ? 0.194f : (float)logo.height / logo.width;
            float[] at = MenuBackdrop.logoPlace(w, h, aspect);
            float lw = at[2], lh = lw * aspect, left = at[0] - lw / 2f, below = at[1] - lh / 2f;
            if(logo != null) MenuBackdrop.drawLogo(logo, glow, at[0], at[1], lw, lh, 1f);
            float barY = below - 52f * px, barH = 4f * px;
            Draw.color(steel);
            Fill.crect(left, barY, lw, barH);
            Draw.color(accent);
            Fill.crect(left, barY, lw * Math.min(progress, 1f), barH);
            Draw.reset();
            Draw.flush();
        }catch(Throwable e){
            failed = true;
            Log.err("[ECLIPSE] loading screen failed, back to the game's", e);
        }
    }

    /** Draws the baked background and the moon at the progress-interpolated point of its path. */
    void drawEclipse(TextureRegion bg, TextureRegion moon, float progress, float w, float h){
        float scale = Math.max(w / bg.width, h / bg.height);
        float dw = bg.width * scale, dh = bg.height * scale;
        float dx = (w - dw) / 2f, dy = (h - dh) / 2f;
        //on a portrait window the sun would be cropped off: keep it at the screen centre
        if(w < h) dx = w / 2f - moonEndX * dw;
        Draw.color(Color.white);
        Draw.rect(bg, dx + dw / 2f, dy + dh / 2f, dw, dh);
        float t = Mathf.clamp(progress);
        float nx = Mathf.lerp(moonStartX, moonEndX, t);
        float ny = Mathf.lerp(moonStartY, moonEndY, t);
        float r = Mathf.lerp(moonStartR, moonEndR, t) / 1080f * dh;
        Draw.rect(moon, dx + nx * dw, dy + ny * dh, r / moonSpriteR, r / moonSpriteR);
    }

    @Override
    public void dispose(){
        super.dispose();
        if(logo != null) logo.texture.dispose();
        if(glow != null) glow.texture.dispose();
        if(backdrop != null) backdrop.texture.dispose();
        if(moon != null) moon.texture.dispose();
    }
}
