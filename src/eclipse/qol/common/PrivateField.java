package eclipse.qol.common;

import java.lang.reflect.*;

/**
 * A private field of one of the game's classes, made accessible once: for the UI hooks that read it every frame, where
 * Arc's Reflect (a lookup per read) would cost too much. Creating one throws if a game update renamed the field.
 */
public class PrivateField{
    final Field field;

    public PrivateField(Class<?> type, String name){
        try{
            field = type.getDeclaredField(name);
            field.setAccessible(true);
        }catch(NoSuchFieldException e){
            throw new IllegalStateException(type.getSimpleName() + "." + name + " not found", e);
        }
    }

    /** This field, if it still has the type the hook expects (throws otherwise). */
    public PrivateField ofType(Class<?> expected){
        if(field.getType() != expected) throw new IllegalStateException(field.getName() + " is no longer a " + expected.getSimpleName());
        return this;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Object owner){
        try{
            return (T)field.get(owner);
        }catch(IllegalAccessException e){
            throw new IllegalStateException(e); //made accessible when created
        }
    }

    public float getFloat(Object owner){
        try{
            return field.getFloat(owner);
        }catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }

    public int getInt(Object owner){
        try{
            return field.getInt(owner);
        }catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }

    public void set(Object owner, Object value){
        try{
            field.set(owner, value);
        }catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }

    public void setFloat(Object owner, float value){
        try{
            field.setFloat(owner, value);
        }catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }
}
