package com.nowplayingirl.client;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Creates key bindings on both old (String category, &lt;=1.21.8) and new
 * (KeyBinding.Category, 1.21.9+) mappings.
 *
 * <p>IMPORTANT — crash fixed in 3.1.2 (production only, 1.21.9–1.21.11):
 * never look a vanilla method up by its Yarn name (e.g.
 * {@code getMethod("create", Identifier.class)}). Loom remaps direct bytecode
 * references to Intermediary when building a release jar, but string literals
 * are NOT remapped, so at runtime {@code Category.create(Identifier)} is named
 * {@code method_74698} ({@code class_304$class_11900}) and the lookup throws
 * {@code NoSuchMethodException}. It worked in dev (Yarn names) and crashed in
 * production. Therefore:
 * <ul>
 *   <li>find the category factory by signature only (static, Identifier -&gt;
 *       Category), never by name;</li>
 *   <li>create the category ONCE and cache it: {@code Category.create(...)}
 *       rejects duplicate registrations, so calling it once per key binding
 *       would fail on the second key binding.</li>
 * </ul>
 */
public final class KeyBindingCompat {
    private KeyBindingCompat() {
    }

    // nowplayingirl:category -> control-screen label key.category.nowplayingirl.category (see lang files).
    private static final Identifier CATEGORY_ID = Identifier.of("nowplayingirl:category");

    private static Object cachedCategory;

    public static KeyBinding create(String id, int code) {
        try {
            for (Constructor<?> c : KeyBinding.class.getConstructors()) {
                Class<?>[] t = c.getParameterTypes();
                if (t.length == 0 || t[0] != String.class) continue;
                if (t.length == 4 && t[2] == int.class) {
                    Object cat = (t[3] == String.class) ? "key.nowplayingirl.category" : category(t[3]);
                    return (KeyBinding) c.newInstance(id, InputUtil.Type.KEYSYM, code, cat);
                }
                if (t.length == 3 && t[1] == int.class) {
                    Object cat = (t[2] == String.class) ? "key.nowplayingirl.category" : category(t[2]);
                    return (KeyBinding) c.newInstance(id, code, cat);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Cannot create key binding " + id, e);
        }
        throw new IllegalStateException("No compatible KeyBinding constructor for " + id);
    }

    private static synchronized Object category(Class<?> categoryType) throws Exception {
        if (cachedCategory != null) return cachedCategory;
        // Preferred: the registering factory create(Identifier), found by signature, name-free.
        for (Method m : categoryType.getDeclaredMethods()) {
            if (!Modifier.isStatic(m.getModifiers()) || m.getParameterCount() != 1
                    || m.getParameterTypes()[0] != Identifier.class
                    || m.getReturnType() != categoryType) continue;
            try {
                m.setAccessible(true);
                cachedCategory = m.invoke(null, CATEGORY_ID);
                return cachedCategory;
            } catch (InvocationTargetException e) {
                // E.g. duplicate registration: fall through to the plain constructor
                // (an equal record instance) below instead of crashing at startup.
                break;
            }
        }
        // Fallback: the record canonical constructor Category(Identifier).
        for (Constructor<?> c : categoryType.getDeclaredConstructors()) {
            if (c.getParameterCount() == 1 && c.getParameterTypes()[0] == Identifier.class) {
                c.setAccessible(true);
                cachedCategory = c.newInstance(CATEGORY_ID);
                return cachedCategory;
            }
        }
        throw new IllegalStateException("No compatible keybind category factory for " + categoryType.getName());
    }
}
