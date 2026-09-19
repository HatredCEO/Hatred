package moonward.free.modules.settings;

import java.util.function.Supplier;
import lombok.Generated;
import moonward.free.Moonward;
import moonward.free.api.events.impl.SettingUpdateEvent;

public abstract class Setting<Value> {
   public final String text;
   public Value object;
   public Value object2;
   public Supplier<Boolean> supplier = () -> true;

   public Setting(String name, Value defaultValue) {
      this.text = name;
      this.object2 = defaultValue;
      this.object = defaultValue;
   }

   public Setting(String name, Value defaultValue, Supplier<Boolean> visible) {
      this.text = name;
      this.object2 = defaultValue;
      this.object = defaultValue;
      this.supplier = visible;
   }

   public void setObject(Value value) {
      SettingUpdateEvent var2 = new SettingUpdateEvent(this);
      Moonward.instance.eventHandler.post(var2);
      if (!var2.isCancelled()) {
         this.object = value;
      }

   }

   public void getObject2() {
      this.object = this.object2;
   }

   public boolean isSupplier() {
      return (Boolean)this.supplier.get();
   }

   @Generated
   public String getText() {
      return this.text;
   }

   @Generated
   public Value getObject() {
      return this.object;
   }

   @Generated
   public Value getObject2() {
      return this.object2;
   }

   @Generated
   public Supplier<Boolean> getSupplier() {
      return this.supplier;
   }

   @Generated
   public void setObject2(Value defaultValue) {
      this.object2 = defaultValue;
   }

   @Generated
   public void setSupplier(Supplier<Boolean> visible) {
      this.supplier = visible;
   }
}
