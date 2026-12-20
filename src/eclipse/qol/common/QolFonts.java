package eclipse.qol.common;

import arc.func.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.scene.*;
import arc.scene.ui.*;
import arc.util.pooling.*;
import mindustry.ui.*;

/**
 * Text sizes in the screens qol code builds. A mod that bakes its fonts at the size they are shown (ECLIPSE's sharp
 * text) plugs in its own {@link Provider}; otherwise the game's fonts are scaled.
 */
public class QolFonts{
    public interface Provider{
        /** Shows a label's text at {@code size} times the UI font. */
        void crisp(Label label, float size);

        /** Draws text at {@code size} times the UI font. */
        void draw(boolean outline, float size, String text, float x, float y, Color color, int align);

        /** The width of text at {@code size} times the UI font. */
        float width(boolean outline, float size, String text);

        /** Keeps a dialog's text sharp while it is drawn scaled by {@code k} ({@link FitDialog}). */
        default void fit(Group dialog, float k){
        }
    }

    /** The game's fonts, scaled. */
    public static Provider provider = new Provider(){
        @Override
        public void crisp(Label label, float size){
            label.setFontScale(size);
        }

        @Override
        public void draw(boolean outline, float size, String text, float x, float y, Color color, int align){
            font(outline).draw(text, x, y, color, size, false, align);
        }

        @Override
        public float width(boolean outline, float size, String text){
            Font font = font(outline);
            float old = font.getData().scaleX;
            GlyphLayout layout = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
            font.getData().setScale(size);
            layout.setText(font, text);
            font.getData().setScale(old);
            float width = layout.width;
            Pools.free(layout);
            return width;
        }

        Font font(boolean outline){
            return outline ? Fonts.outline : Fonts.def;
        }
    };

    /** For Cell.with: a label at {@code size} times the UI font, in place of Cell.fontScale. */
    public static Cons<Label> crisp(float size){
        return label -> provider.crisp(label, size);
    }

    public static void draw(boolean outline, float size, String text, float x, float y, Color color, int align){
        provider.draw(outline, size, text, x, y, color, align);
    }

    public static float width(boolean outline, float size, String text){
        return provider.width(outline, size, text);
    }
}
