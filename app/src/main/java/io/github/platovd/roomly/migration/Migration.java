package io.github.platovd.roomly.migration;

public record Migration(
        long version,
        String description,
        String upScript,
        String downScript
) {
    public boolean hasDownScript() {
        return downScript != null && !downScript.isBlank();
    }
}
