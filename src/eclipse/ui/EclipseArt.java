package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.ui.layout.*;
import arc.util.*;

import static eclipse.ui.EclipseStyles.*;

/**
 * ECLIPSE's eclipse: a corona fading from gold through amber to a hint of cyan, two dashed rings turning opposite ways,
 * the black moon and its gold rim, and the intro in which the moon crosses the sun. The main menu, the loading screen,
 * the deployment intro and the in-game eclipse event all draw it from here.
 */
public class EclipseArt{
    /** The eclipse's centre and radius on a screen of this size: right of centre, or higher and centred on a narrow one. */
    static float eclipseX(float w){
        return w * (w < Scl.scl(768f) ? 0.5f : 0.68f);
    }

    static float eclipseY(float w, float h){
        return h * (1f - (w < Scl.scl(768f) ? 0.35f : 0.48f));
    }

    static float eclipseR(float w, float h){
        return Math.min(w, h) * (w < Scl.scl(768f) ? 0.16f : 0.19f);
    }

    /**
     * The ECLIPSE's eclipse, shared by the main menu and the in-game wave event ({@link eclipse.systems.EclipseEvent}):
     * centre and radius, time, opacity (for fading in and out) and the size of one screen pixel in the units drawn in.
     */
    public static void drawEclipse(float cx, float cy, float r, float t, float alpha, float px){
        corona(cx, cy, r, alpha, px, background);
        rings(cx, cy, r, t, alpha, px);
        disk(cx, cy, r, alpha);
        rim(cx, cy, r, alpha, px);
    }

    /** Corona: gold at the rim, through amber to a faint cyan, fading out into {@code fade} at 2.6 radii (as rings of the gradient). */
    static void corona(float cx, float cy, float r, float alpha, float px, Color fade){
        float inner = r * 0.92f, outer = r * 2.6f;
        int steps = 64;
        float step = (outer - inner) / steps;
        Lines.stroke(step + px);
        for(int i = 0; i < steps; i++){
            float f = (i + 0.5f) / steps;
            if(f < 0.18f){
                Tmp.c1.set(accent).a(0.55f).lerp(Tmp.c2.set(eclipseAmber).a(0.22f), f / 0.18f);
            }else if(f < 0.5f){
                Tmp.c1.set(eclipseAmber).a(0.22f).lerp(Tmp.c2.set(eclipseCyan).a(0.06f), (f - 0.18f) / 0.32f);
            }else{
                Tmp.c1.set(eclipseCyan).a(0.06f).lerp(Tmp.c2.set(fade).a(0f), (f - 0.5f) / 0.5f);
            }
            Draw.color(Tmp.c1.a(Tmp.c1.a * alpha));
            Lines.circle(cx, cy, inner + step * (i + 0.5f));
        }
    }

    /** Dash, gap, dash, gap... of the two rings, in screen pixels. */
    static final float[] goldDashes = {12f, 18f, 4f, 18f}, cyanDashes = {6f, 24f};
    /** The craters' layout: the same every frame. */
    static final Rand craters = new Rand();

    /** Rings: gold (dash 12, gap 18, dash 4, gap 18) turning one way, cyan (dash 6, gap 24) the other way, a little slower. */
    static void rings(float cx, float cy, float r, float t, float alpha, float px){
        float angle = t * 0.0022f * Mathf.radDeg;
        Lines.stroke(1.2f * px);
        Draw.color(accent, 0.24f * alpha);
        dashed(cx, cy, r * 1.38f, angle, goldDashes, px);
        Draw.color(eclipseCyan, 0.2f * alpha);
        dashed(cx, cy, r * 1.65f, -angle * 0.8f, cyanDashes, px);
    }

    /** The moon: the black disk, its inner rim catching light on the upper left, and a few barely-there craters. */
    static void disk(float cx, float cy, float r, float alpha){
        Draw.color(eclipseDisk, alpha);
        circle(cx, cy, r);
        for(int i = 0; i < 10; i++){
            float f = i / 10f;
            Draw.color(accent, 0.05f * (1f - f) * alpha);
            Lines.stroke(r * 0.03f);
            Lines.circle(cx - r * 0.02f * (1f - f), cy + r * 0.02f * (1f - f), r * (0.985f - f * 0.09f));
        }
        Draw.color(eclipseDisk, alpha);
        circle(cx + r * 0.05f, cy - r * 0.05f, r * 0.86f);
        craters.setSeed(31);
        for(int i = 0; i < 14; i++){
            float a = craters.random(360f), d = r * (float)Math.sqrt(craters.random(0.72f)), cr = r * craters.random(0.05f, i < 4 ? 0.3f : 0.12f);
            Draw.color(i < 4 ? crater : craterLight, (i < 4 ? 0.55f : 0.35f) * alpha);
            circle(cx + Angles.trnsx(a, d), cy + Angles.trnsy(a, d), cr);
        }
    }

    /** Set while the loading screen draws: the atlas may be there but not ready yet (its circle shows as a black square). */
    static boolean loadingScreen;

    /** A filled circle: the atlas's smooth one, or a polygon on the loading screen (before the game's sprites are ready). */
    static void circle(float x, float y, float r){
        if(!loadingScreen && Core.atlas != null && Core.atlas.has("circle")){
            Fill.circle(x, y, r);
        }else{
            Fill.poly(x, y, Math.max(12, Math.min(96, (int)(r / 3f))), r);
        }
    }

    static void rim(float cx, float cy, float r, float alpha, float px){
        Draw.color(accent, 0.85f * alpha);
        Lines.stroke(2f * px);
        Lines.circle(cx, cy, r);
    }

    /**
     * The intro at T seconds: until 1.3 s the moon slides over the sun from the lower left while the sun's glow fades
     * with the part still showing; around 1.3 s the last bead of light flashes on the rim (the diamond ring); from 1.2 s
     * the corona, rings and gold rim bloom.
     */
    static void drawIntro(float cx, float cy, float r, float t, float T, float px){
        float e = Interp.pow3.apply(Mathf.clamp(T / 1.3f)), dx = -1.45f * r * (1f - e), dy = -0.35f * r * (1f - e);
        float visible = 1f - overlap(Mathf.len(dx, dy), r) / (Mathf.PI * r * r), glow = (float)Math.pow(Mathf.clamp(visible), 0.7f);
        Draw.blend(Blending.additive);
        if(glow > 0.002f) Fill.light(cx, cy, 64, r * 3.4f, Tmp.c1.set(1f, 0.93f, 0.75f, 0.6f * glow), Tmp.c2.set(1f, 0.67f, 0.24f, 0f));
        Draw.blend();
        float bloom = smooth(1.2f, 2.3f, T);
        if(bloom > 0f){
            corona(cx, cy, r, bloom, px, background);
            rings(cx, cy, r, t, bloom, px);
        }
        if(visible > 0.0005f) Fill.light(cx, cy, 64, r, Tmp.c1.set(sunLight), Tmp.c2.set(sunEdge));
        disk(cx + dx, cy + dy, r, 1f);
        //the diamond ring, where the moon is heading (right and up)
        float k = smooth(1.1f, 1.3f, T) * (1f - smooth(1.42f, 1.8f, T));
        if(k > 0f){
            float a = Angles.angle(1.45f, 0.35f), bx = cx + Angles.trnsx(a, r), by = cy + Angles.trnsy(a, r), len = r * 2.4f, half = r * 0.06f;
            Draw.blend(Blending.additive);
            Fill.light(bx, by, 40, r * 0.6f, Tmp.c1.set(1f, 1f, 1f, k), Tmp.c2.set(1f, 0.78f, 0.43f, 0f));
            float bright = Tmp.c1.set(1f, 0.98f, 0.92f, 0.7f * k).toFloatBits(), clear = Tmp.c2.set(1f, 0.86f, 0.6f, 0f).toFloatBits();
            Fill.quad(bx - len, by, clear, bx, by - half, bright, bx, by + half, bright, bx - len, by, clear);
            Fill.quad(bx + len, by, clear, bx, by + half, bright, bx, by - half, bright, bx + len, by, clear);
            Draw.blend();
        }
        float rimIn = smooth(1.25f, 1.7f, T);
        if(rimIn > 0f) rim(cx, cy, r, rimIn, px);
    }

    /** The area two discs of radius r overlap when their centres are d apart. */
    static float overlap(float d, float r){
        if(d >= 2f * r) return 0f;
        return 2f * r * r * (float)Math.acos(d / (2f * r)) - d / 2f * (float)Math.sqrt(4f * r * r - d * d);
    }

    static float smooth(float from, float to, float v){
        return Interp.smooth.apply(Mathf.clamp((v - from) / (to - from)));
    }

    /** A dashed circle: the pattern (dash, gap, dash, gap... in screen pixels of size px) repeated around it, rotated by an angle. */
    static void dashed(float cx, float cy, float radius, float rotation, float[] pattern, float px){
        float circumference = Mathf.PI2 * radius, at = 0f;
        int k = 0;
        while(at < circumference){
            float len = pattern[k % pattern.length] * px;
            if(k % 2 == 0){
                float a1 = rotation + at / circumference * 360f, a2 = rotation + Math.min(at + len, circumference) / circumference * 360f;
                Lines.line(cx + Angles.trnsx(a1, radius), cy + Angles.trnsy(a1, radius), cx + Angles.trnsx(a2, radius), cy + Angles.trnsy(a2, radius));
            }
            at += len;
            k++;
        }
    }
}
