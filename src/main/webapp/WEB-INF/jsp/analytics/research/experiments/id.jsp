<content:title>
    ${researchExperiment}
</content:title>

<content:section cssId="experimentPage">
    <div class="row">
        <h5>Experiment: <code><content:gettitle /></code></h5>
        <blockquote class="deep-purple lighten-5" style="padding: 1em;">
            <span class="grey-text">Theory:</span> ${researchExperiment.theory}
        </blockquote>
    </div>
    
    <div class="row">
        <table class="bordered highlight">
            <thead>
                <th>Data Type</th>
                <th><code>CONTROL</code></th>
                <th><code>TREATMENT</code></th>
            </thead>
            <tbody>
                <tr>
                    <td>📝 Literacy assessment events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyAssessmentEvents_CONTROL) * 100 / (fn:length(literacyAssessmentEvents_CONTROL) + fn:length(literacyAssessmentEvents_TREATMENT))}%"></div>
                        </div>
                        ${fn:length(literacyAssessmentEvents_CONTROL)}
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyAssessmentEvents_TREATMENT) * 100 / (fn:length(literacyAssessmentEvents_CONTROL) + fn:length(literacyAssessmentEvents_TREATMENT))}%"></div>
                        </span>
                        ${fn:length(literacyAssessmentEvents_TREATMENT)}
                    </td>
                </tr>

                <tr>
                    <td>📖 Literacy learning events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyLearningEvents_CONTROL) * 100 / (fn:length(literacyLearningEvents_CONTROL) + fn:length(literacyLearningEvents_TREATMENT))}%"></div>
                        </div>
                        ${fn:length(literacyLearningEvents_CONTROL)}
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyLearningEvents_TREATMENT) * 100 / (fn:length(literacyLearningEvents_CONTROL) + fn:length(literacyLearningEvents_TREATMENT))}%"></div>
                        </span>
                        ${fn:length(literacyLearningEvents_TREATMENT)}
                    </td>
                </tr>

                <tr>
                    <td>🧮 Numeracy assessment events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyAssessmentEvents_CONTROL) * 100 / (fn:length(numeracyAssessmentEvents_CONTROL) + fn:length(numeracyAssessmentEvents_TREATMENT))}%"></div>
                        </div>
                        ${fn:length(numeracyAssessmentEvents_CONTROL)}
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyAssessmentEvents_TREATMENT) * 100 / (fn:length(numeracyAssessmentEvents_CONTROL) + fn:length(numeracyAssessmentEvents_TREATMENT))}%"></div>
                        </span>
                        ${fn:length(numeracyAssessmentEvents_TREATMENT)}
                    </td>
                </tr>

                <tr>
                    <td>🔢 Numeracy learning events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyLearningEvents_CONTROL) * 100 / (fn:length(numeracyLearningEvents_CONTROL) + fn:length(numeracyLearningEvents_TREATMENT))}%"></div>
                        </div>
                        ${fn:length(numeracyLearningEvents_CONTROL)}
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyLearningEvents_TREATMENT) * 100 / (fn:length(numeracyLearningEvents_CONTROL) + fn:length(numeracyLearningEvents_TREATMENT))}%"></div>
                        </span>
                        ${fn:length(numeracyLearningEvents_TREATMENT)}
                    </td>
                </tr>

                <tr>
                    <td>🔤 Word learning events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(wordLearningEvents_CONTROL) * 100 / (fn:length(wordLearningEvents_CONTROL) + fn:length(wordLearningEvents_TREATMENT))}%"></div>
                        </div>
                        ${fn:length(wordLearningEvents_CONTROL)}
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(wordLearningEvents_TREATMENT) * 100 / (fn:length(wordLearningEvents_CONTROL) + fn:length(wordLearningEvents_TREATMENT))}%"></div>
                        </span>
                        ${fn:length(wordLearningEvents_TREATMENT)}
                    </td>
                </tr>

                <tr>
                    <td>🎬 Video learning events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(videoLearningEvents_CONTROL) * 100 / (fn:length(videoLearningEvents_CONTROL) + fn:length(videoLearningEvents_TREATMENT))}%"></div>
                        </div>
                        ${fn:length(videoLearningEvents_CONTROL)}
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(videoLearningEvents_TREATMENT) * 100 / (fn:length(videoLearningEvents_CONTROL) + fn:length(videoLearningEvents_TREATMENT))}%"></div>
                        </span>
                        ${fn:length(videoLearningEvents_TREATMENT)}
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
</content:section>
