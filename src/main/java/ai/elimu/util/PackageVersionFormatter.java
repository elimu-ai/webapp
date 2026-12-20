package ai.elimu.util;

public class PackageVersionFormatter {

  public static String format(Integer versionCode) {
    if (versionCode == null) {
      return null;
    }

    int major = versionCode / 1_000_000;
    int minor = (versionCode / 1_000) % 1_000;
    int patch = versionCode % 1_000;
    return "v" + major + "." + minor + "." + patch;
  }
}
