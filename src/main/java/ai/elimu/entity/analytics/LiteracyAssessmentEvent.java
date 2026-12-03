package ai.elimu.entity.analytics;

import ai.elimu.model.v2.enums.content.LiteracySkill;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class LiteracyAssessmentEvent extends AssessmentEvent {

  @NotNull
  @Enumerated(EnumType.STRING)
  private LiteracySkill literacySkill;
}
