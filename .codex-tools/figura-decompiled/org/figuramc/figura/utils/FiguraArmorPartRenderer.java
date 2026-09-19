package org.figuramc.figura.utils;

import net.minecraft.class_10034;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_572;
import org.figuramc.figura.model.ParentType;

public interface FiguraArmorPartRenderer<S extends class_10034, A extends class_572<S>> {
   void renderArmorPart(class_4587 var1, class_4597 var2, int var3, A var4, class_1799 var5, class_1304 var6, ParentType var7);
}
