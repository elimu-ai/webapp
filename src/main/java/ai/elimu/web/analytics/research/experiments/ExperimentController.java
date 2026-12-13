package ai.elimu.web.analytics.research.experiments;

import ai.elimu.dao.LiteracyAssessmentEventDao;
import ai.elimu.dao.LiteracyLearningEventDao;
import ai.elimu.dao.NumeracyAssessmentEventDao;
import ai.elimu.dao.NumeracyLearningEventDao;
import ai.elimu.dao.VideoLearningEventDao;
import ai.elimu.dao.WordLearningEventDao;
import ai.elimu.model.v2.enums.analytics.research.ExperimentGroup;
import ai.elimu.model.v2.enums.analytics.research.ResearchExperiment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/analytics/research/experiments/{researchExperiment}")
@RequiredArgsConstructor
@Slf4j
public class ExperimentController {

  private final LiteracyAssessmentEventDao literacyAssessmentEventDao;

  private final LiteracyLearningEventDao literacyLearningEventDao;

  private final NumeracyAssessmentEventDao numeracyAssessmentEventDao;

  private final NumeracyLearningEventDao numeracyLearningEventDao;

  private final WordLearningEventDao wordLearningEventDao;

  
  private final VideoLearningEventDao videoLearningEventDao;

  @GetMapping
  public String handleRequest(@PathVariable ResearchExperiment researchExperiment, Model model) {
    log.info("handleRequest");

    log.info("researchExperiment: " + researchExperiment);
    
    model.addAttribute("researchExperiment", researchExperiment);

    
    model.addAttribute("literacyAssessmentEvents_CONTROL", literacyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("literacyAssessmentEvents_TREATMENT", literacyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    model.addAttribute("literacyLearningEvents_CONTROL", literacyLearningEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("literacyLearningEvents_TREATMENT", literacyLearningEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    model.addAttribute("numeracyAssessmentEvents_CONTROL", numeracyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("numeracyAssessmentEvents_TREATMENT", numeracyAssessmentEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    model.addAttribute("numeracyLearningEvents_CONTROL", numeracyLearningEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("numeracyLearningEvents_TREATMENT", numeracyLearningEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    model.addAttribute("wordLearningEvents_CONTROL", wordLearningEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("wordLearningEvents_TREATMENT", wordLearningEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    


    model.addAttribute("videoLearningEvents_CONTROL", videoLearningEventDao.readAll(researchExperiment, ExperimentGroup.CONTROL));
    model.addAttribute("videoLearningEvents_TREATMENT", videoLearningEventDao.readAll(researchExperiment, ExperimentGroup.TREATMENT));

    return "analytics/research/experiments/id";
  }
}
