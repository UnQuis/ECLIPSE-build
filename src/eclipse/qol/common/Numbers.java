package eclipse.qol.common;

import arc.*;
import arc.util.*;
import mindustry.core.*;

/** How the screens write numbers, so a rate reads the same everywhere (ECLIPSE: the Codex, the build examples, the production panel). */
public class Numbers{
    /** Per second: "0.67/s", "12.5/s" (two decimals below 10, one above). */
    /** The text with a "+" in front when the value is positive. */
    public static String signed(float value, String text){
        return (value > 0f ? "+" : "") + text;
    }

    public static String rate(float perSecond){
        return Strings.autoFixed(perSecond, Math.abs(perSecond) < 10f ? 2 : 1) + "/s";
    }

    /** "2 every 1.5 s" for one craft's amount, or "x2" when the time is unknown. */
    public static String perCraft(int amount, float seconds){
        return seconds > 0f ? Core.bundle.format("eclipse-wiki.per-craft", amount, Strings.autoFixed(seconds, 1)) : "x" + amount;
    }

    /** A value with up to two decimals: "1.33", "8". */
    public static String value(float v){
        return Strings.autoFixed(Math.round(v * 100f) / 100f, 2);
    }

    /** A count of items: exact below 10 000, then 12.5k, 3.4mil. */
    public static String amount(float v){
        return v >= 10000f ? UI.formatAmount((long)v) : String.valueOf((int)v);
    }

    /** Power per second, short enough for tiles and graph scales at any level. */
    public static String power(float perSecond){
        return shortNumber(perSecond) + "/s";
    }

    /** 950, 12.5k, 3.4mil, 1.2bil. */
    public static String shortNumber(float v){
        float a = Math.abs(v);
        String sign = v < 0f ? "-" : "";
        if(a >= 1e9f) return sign + Strings.autoFixed(a / 1e9f, 1) + "bil";
        if(a >= 1e6f) return sign + Strings.autoFixed(a / 1e6f, 1) + "mil";
        if(a >= 1e4f) return sign + Strings.autoFixed(a / 1e3f, 1) + "k";
        return sign + Strings.autoFixed(a, a >= 10f ? 0 : 2);
    }
}
