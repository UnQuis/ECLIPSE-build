package eclipse.qol.common;

import arc.*;
import arc.scene.*;
import arc.func.*;
import arc.graphics.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import mindustry.gen.*;
import mindustry.ui.*;
import mindustry.ui.dialogs.*;

import static eclipse.qol.common.QolStyles.*;
import static mindustry.Vars.*;

/** Widgets the screens share: tags, headings, callouts, a dialog's frame and a search box. */
public class QolWidgets{

    /** A screen too narrow for a sidebar beside the page (a phone held upright). */
    public static boolean narrow(){
        return Core.graphics.getWidth() / Scl.scl(1f) < 760f;
    }

    /** A small tag in a colour ("TIER III · 480/s", "HEAT 8"). */
    public static void tag(Table t, String text, Color color){
        t.table(solid(raised), b -> b.add(text.toUpperCase()).color(color).with(QolFonts.crisp(0.75f)).pad(2f, 7f, 2f, 7f)).pad(2f);
    }

    /**
     * Gives a full-screen dialog ECLIPSE's frame instead of the game's title and gold line: a solid dark backdrop with a
     * border, a top bar (returned, for the dialog to fill) and the dialog's content under it.
     */
    public static Table frame(BaseDialog d){
        d.clearChildren();
        d.background(box(deep, steel, 2f, 0f));
        Table bar = new Table(edge(well, steel, 2f, 0));
        bar.left().margin(8f, 10f, 8f, 10f);
        d.add(bar).growX().row();
        d.add(d.cont).grow();
        return bar;
    }

    /**
     * Keeps a text button's label on one line. Arc wraps button labels, and a wrapped label that was once laid out
     * narrow keeps that narrow width ("Overv / iew").
     */
    public static void oneLine(TextButton b){
        b.getLabel().setWrap(false);
    }

    /** An icon button's words: on one line, a little apart from the icon and the button's edge. */
    public static void iconText(TextButton b){
        oneLine(b);
        if(b.getText().length() > 0) b.getLabelCell().padLeft(6f).padRight(4f);
    }

    /** The close button at the right end of a top bar. */
    public static void closeButton(Table bar, Runnable hide){
        bar.button(Icon.cancel, iconButton(), 20f, hide).size(44f).padLeft(8f);
    }

    /** Fills s with a dark search field and its icon; returns the text field. */
    public static TextField searchBox(Table s, String text, String hintKey, Cons<String> changed){
        s.background(box(panel, steel, 1f, 0f));
        s.left().margin(0f, 10f, 0f, 6f);
        s.image(Icon.zoom).size(18f).color(dim).padRight(8f);
        TextField.TextFieldStyle style = new TextField.TextFieldStyle(Styles.defaultField);
        style.background = style.focusedBackground = style.disabledBackground = new BaseDrawable();
        TextField field = s.field(text, style, changed::get).growX().height(40f).get();
        field.setMessageText(Core.bundle.get(hintKey));
        return field;
    }

    /** A section heading: small grey capitals with a rule after it. */
    public static void header(Table t, String text){
        t.table(h -> {
            h.left();
            h.add(text.toUpperCase()).color(dim).with(QolFonts.crisp(0.8f)).padRight(10f);
            h.image().color(steel).height(1f).growX();
        }).growX().padTop(14f).padBottom(6f).row();
    }

    /** A callout: kind 1 tip (green), 2 warning (red), 3 what comes next (blue). */
    public static Table callout(int kind, String title, String text, float width){
        Color c = kind == 2 ? bad : kind == 1 ? good : cyan;
        //the game font has no tick: the game's own icons
        Drawable mark = kind == 2 ? Icon.warning : kind == 1 ? Icon.ok : Icon.right;
        Table t = new Table(card());
        t.top().left();
        t.table(box(Color.clear, c, 2f, 0f), m -> m.image(mark).size(16f).color(c)).size(28f).top().padRight(10f);
        t.table(body -> {
            body.top().left().defaults().left();
            if(!title.isEmpty()) body.add(title).color(Color.white).wrap().width(width - 60f).padBottom(2f).row();
            body.add(text).color(subtle).wrap().width(width - 60f);
        }).growX();
        return t;
    }

    /**
     * Adds a button to the game's pause menu, just above Quit (at the end if there is none). Call it from a
     * ui.paused.shown() listener: the game builds the menu again each time it opens.
     */
    public static void addPauseButton(Table cont, TextButton button){
        button.remove();
        Cell<?> quitCell = cont.getCells().find(c -> c.get() instanceof TextButton b && (isText(b.getText().toString(), "save.quit") || isText(b.getText().toString(), "quit")));
        if(quitCell != null){
            Element quit = quitCell.get();
            Cell<?> widest = quitCell;
            for(Cell<?> c : cont.getCells()) if(c.get() instanceof TextButton && c.minWidth() > widest.minWidth()) widest = c;
            Cell<?> quitLayout = new Cell<>().set(quitCell);
            quitCell.setElement(button);
            if(widest != quitCell) quitCell.set(widest);
            cont.row();
            cont.add(quit).set(quitLayout);
        }else{
            cont.row();
            cont.add(button).colspan(2).width(mobile ? 220f : 450f).height(55f).pad(5f);
        }
    }

    /** Whether a label shows the game's text for a bundle key (how vanilla's own buttons are told apart). */
    public static boolean isText(String text, String key){
        return Core.bundle.has(key) && Core.bundle.get(key).equals(text);
    }
}
