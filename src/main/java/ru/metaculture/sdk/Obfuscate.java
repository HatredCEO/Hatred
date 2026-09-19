package ru.metaculture.sdk;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * Примеры использования:
 * @Obfuscate(
 *     preset = Obfuscate.Preset.HEAVY,
 *     const_flow = true,
 *     const_flow_type = Obfuscate.ConstFlow.HEAVY,
 *     control_flow = true,
 *     control_flow_type = Obfuscate.ControlFlow.FLAT,
 *     string_encrypt = true,
 *     string_encrypt_type = Obfuscate.StringEncrypt.AES,
 *     number_encrypt = true,
 *     number_encrypt_type = Obfuscate.NumberEncrypt.HEAVY,
 *     invoke_dynamic = true,
 *     hide_reflection = true,
 *     dead_code = true,
 *     dead_code_type = Obfuscate.DeadCode.MEDIUM,
 *     junk_code = true,
 *     strip_debug = false,
 *     watermark = true,
 *     watermark_text = "ACME"
 * )
 *
 * @Obfuscate(preset = Obfuscate.Preset.HEAVY)
 * @Obfuscate(const_flow = true, const_flow_type = Obfuscate.ConstFlow.HEAVY)
 * @Obfuscate(control_flow = true, control_flow_type = Obfuscate.ControlFlow.FLAT)
 * @Obfuscate(string_encrypt = true, string_encrypt_type = Obfuscate.StringEncrypt.AES)
 * @Obfuscate(number_encrypt = true, number_encrypt_type = Obfuscate.NumberEncrypt.HEAVY)
 * @Obfuscate(invoke_dynamic = true)
 * @Obfuscate(hide_reflection = true)
 * @Obfuscate(dead_code = true, dead_code_type = Obfuscate.DeadCode.MEDIUM)
 * @Obfuscate(junk_code = true)
 * @Obfuscate(strip_debug = false)
 * @Obfuscate(watermark = true, watermark_text = "ACME")
 */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Obfuscate {
    Preset preset() default Preset.DEFAULT;

    boolean const_flow() default false;
    ConstFlow const_flow_type() default ConstFlow.MEDIUM;

    boolean control_flow() default false;
    ControlFlow control_flow_type() default ControlFlow.MIXED;

    boolean string_encrypt() default false;
    StringEncrypt string_encrypt_type() default StringEncrypt.XOR;

    boolean number_encrypt() default false;
    NumberEncrypt number_encrypt_type() default NumberEncrypt.LIGHT;

    boolean invoke_dynamic() default false;
    boolean hide_reflection() default false;
    boolean dead_code() default false;
    DeadCode dead_code_type() default DeadCode.LIGHT;
    boolean junk_code() default false;
    boolean strip_debug() default true;

    boolean watermark() default false;
    String watermark_text() default "";

    enum Preset {
        DEFAULT,
        LIGHT,
        MEDIUM,
        HEAVY,
        EXTREME
    }

    enum ConstFlow {
        LIGHT,
        MEDIUM,
        HEAVY
    }

    enum ControlFlow {
        SPLIT,
        FLAT,
        MIXED
    }

    enum StringEncrypt {
        XOR,
        AES,
        RC4,
        SHACAL2
    }

    enum NumberEncrypt {
        LIGHT,
        HEAVY
    }

    enum DeadCode {
        LIGHT,
        MEDIUM,
        HEAVY
    }
}


