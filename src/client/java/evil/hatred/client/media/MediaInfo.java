package evil.hatred.client.media;

public record MediaInfo(boolean ok, boolean hasSession, String title, String artist, String album,
                        String coverBase64, String sourceApp, String status, boolean playing,
                        long positionSeconds, long durationSeconds, String error) {
    public static final MediaInfo EMPTY = new MediaInfo(true, false, "", "", "", "", "", "", false, 0L, 0L, "");

    public boolean displayable() {
        return ok && hasSession && (!title.isBlank() || !artist.isBlank());
    }

    public String displayTitle() {
        return title.isBlank() ? "Unknown title" : title;
    }

    public String displayArtist() {
        return artist.isBlank() ? friendlySource() : artist;
    }

    public String friendlySource() {
        String source = sourceApp == null ? "" : sourceApp.toLowerCase();
        if (source.contains("spotify")) return "Spotify";
        if (source.contains("chrome")) return "Chrome";
        if (source.contains("msedge")) return "Edge";
        if (source.contains("firefox")) return "Firefox";
        if (source.contains("youtube")) return "YouTube";
        return sourceApp == null || sourceApp.isBlank() ? "Media" : sourceApp;
    }
}
