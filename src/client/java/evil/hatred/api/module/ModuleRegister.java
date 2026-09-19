/*
 * Decompiled with CFR 0.152.
 */
package evil.hatred.api.module;

import evil.hatred.api.module.Category;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(value=RetentionPolicy.RUNTIME)
public @interface ModuleRegister {
    public String name();

    public Category category();

    public int bind() default -999;

    public String description() default "";
}

