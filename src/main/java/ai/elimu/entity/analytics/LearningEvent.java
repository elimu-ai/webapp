package ai.elimu.entity.analytics;

import ai.elimu.entity.BaseEntity;
import ai.elimu.entity.application.Application;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import ai.elimu.util.PackageVersionFormatter;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import java.util.Calendar;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public abstract class LearningEvent extends BaseEntity {

  @NotNull
  @Temporal(TemporalType.TIMESTAMP)
  private Calendar timestamp;

  /**
   * A 64-bit number (expressed as a hexadecimal string), unique to each combination of 
   * app-signing key, user, and device.
   * 
   * See https://developer.android.com/reference/android/provider/Settings.Secure#ANDROID_ID
   */
  @NotNull
  private String androidId;

  /**
   * The package name of the {@link #application} where the learning event occurred.
   */
  @NotNull
  private String packageName;

  /**
   * The {@code versionCode} of the app (see {@link #packageName}) that reported the event.
   * E.g. {@code 1002003}.
   * <p>
   * Will be {@code null} for events that were stored before this field was introduced.
   * <p>
   * See https://developer.android.com/reference/android/content/pm/PackageInfo#versionCode
   */
  private Integer packageVersion;

  public String getFormattedPackageVersion() {
    return PackageVersionFormatter.format(packageVersion);
  }

  /**
   * This field will only be populated if a corresponding {@link Application} can be found in the database for the {@link #packageName}.
   */
  @ManyToOne
  private Application application;

  /**
   * Any additional data should be stored in the format of a JSON object.
   * </p>
   * <p>
   * Example:
   * <pre>
   * {'video_playback_position_ms': 27946}
   * </pre>
   */
  @Column(length = 1024)
  private String additionalData;

  private ResearchExperiment researchExperiment;

  private ExperimentGroup experimentGroup;
}
