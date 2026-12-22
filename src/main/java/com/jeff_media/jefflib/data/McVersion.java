package com.jeff_media.jefflib.data;

// Overrides JeffLib's McVersion, which crashes on Paper 26.x version strings
import java.util.Objects;
import org.bukkit.Bukkit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class McVersion
implements Comparable<McVersion> {
    private static final McVersion CURRENT_VERSION;
    private static final McVersion v1_17;
    private final int major;
    private final int minor;
    private final int patch;

    public McVersion(int major, int minor) {
        this(major, minor, 0);
    }

    public McVersion(int major, int minor, int patch) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }

    public static McVersion current() {
        return CURRENT_VERSION;
    }

    public boolean hasVersionInNmsPackageName() {
        return !this.isAtLeast(v1_17);
    }

    public boolean isAtLeast(McVersion other) {
        return this.compareTo(other) >= 0;
    }

    @Override
    public int compareTo(McVersion other) {
        if (this.major > other.major) {
            return 3;
        }
        if (other.major > this.major) {
            return -3;
        }
        if (this.minor > other.minor) {
            return 2;
        }
        if (other.minor > this.minor) {
            return -2;
        }
        return Integer.compare(this.patch, other.patch);
    }

    public int getMajor() {
        return this.major;
    }

    public int getMinor() {
        return this.minor;
    }

    public int getPatch() {
        return this.patch;
    }

    public int hashCode() {
        return Objects.hash(this.major, this.minor, this.patch);
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        McVersion mcVersion = (McVersion)o;
        return this.major == mcVersion.major && this.minor == mcVersion.minor && this.patch == mcVersion.patch;
    }

    public String toString() {
        return this.getName();
    }

    public String getName() {
        if (this.patch == 0) {
            return this.major + "." + this.minor;
        }
        return this.major + "." + this.minor + "." + this.patch;
    }

    public boolean isAtLeast(int major, int minor, int patch) {
        return this.isAtLeast(new McVersion(major, minor, patch));
    }

    public boolean isAtLeast(int major, int minor) {
        return this.isAtLeast(new McVersion(major, minor));
    }

    static {
        v1_17 = new McVersion(1, 17);
        // Handles "1.21.4-R0.1-SNAPSHOT", "26.3-R0.1-SNAPSHOT" and Paper's "26.3.build.190-stable"
        Matcher m = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?").matcher(Bukkit.getBukkitVersion());
        if (!m.find()) {
            throw new IllegalStateException("Unknown server version: " + Bukkit.getBukkitVersion());
        }
        CURRENT_VERSION = new McVersion(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), m.group(3) == null ? 0 : Integer.parseInt(m.group(3)));
    }
}

