package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.scene.style.*;
import arc.scene.ui.*;

/**
 * The menus' button: shows its lit look (the gold frame) while hovered, or while {@code lit} says so (chosen with the
 * arrow keys, its panel open). Its contents read {@link #lit()} to colour themselves the same way.
 */
public class LitButton extends Button{
    final Drawable look;
    final Boolf<Button> lit;

    public LitButton(ButtonStyle style, Boolf<Button> lit){
        super(style);
        look = style.up;
        this.lit = lit;
    }

    public LitButton(ButtonStyle style){
        this(style, b -> false);
    }

    /** A style with its normal look, and its lit look when hovered or pressed. */
    public static ButtonStyle style(Drawable look, Drawable litLook){
        ButtonStyle style = new ButtonStyle();
        style.up = look;
        style.over = style.down = litLook;
        return style;
    }

    /** No hover look while another dialog covers the button: it would never see the mouse leave. */
    @Override
    public boolean isOver(){
        Dialog top = Core.scene.getDialog();
        return super.isOver() && (top == null || isDescendantOf(top));
    }

    public boolean lit(){
        return isOver() && !isDisabled() || lit.get(this);
    }

    @Override
    public void act(float delta){
        super.act(delta);
        getStyle().up = lit() ? getStyle().over : look;
    }
}
