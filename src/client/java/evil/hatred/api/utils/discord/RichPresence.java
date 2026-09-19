package evil.hatred.api.utils.discord;

import com.google.gson.JsonObject;

public final class RichPresence {
    private String details;
    private String state;
    private String largeImage;
    private String largeText;
    private Long start;

    public void setDetails(String details) {
        this.details = details;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setLargeImage(String image, String text) {
        this.largeImage = image;
        this.largeText = text;
    }

    public void setStart(long start) {
        this.start = start;
    }

    JsonObject toJson() {
        JsonObject activity = new JsonObject();
        addString(activity, "details", this.details);
        addString(activity, "state", this.state);

        if (this.largeImage != null || this.largeText != null) {
            JsonObject assets = new JsonObject();
            addString(assets, "large_image", this.largeImage);
            addString(assets, "large_text", this.largeText);
            activity.add("assets", assets);
        }

        if (this.start != null) {
            JsonObject timestamps = new JsonObject();
            timestamps.addProperty("start", this.start);
            activity.add("timestamps", timestamps);
        }

        return activity;
    }

    private static void addString(JsonObject object, String key, String value) {
        if (value != null && !value.isBlank()) {
            object.addProperty(key, value);
        }
    }
}
