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
                    <td>🎓 Students</td>
                    <c:set var="studentCount_TOTAL" value="${studentCount_CONTROL + studentCount_TREATMENT}" />
                    <td>
                        <c:choose>
                            <c:when test="${studentCount_TOTAL > 0}">
                                <div class="progress">
                                    <div class="determinate" style="width: ${studentCount_CONTROL * 100 / studentCount_TOTAL}%"></div>
                                </div>
                                <fmt:formatNumber value="${studentCount_CONTROL}" /> (<fmt:formatNumber value="${studentCount_CONTROL / studentCount_TOTAL}" type="percent" maxFractionDigits="1" />)
                            </c:when>
                            <c:otherwise>0</c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${studentCount_TOTAL > 0}">
                                <div class="progress">
                                    <div class="determinate" style="width: ${studentCount_TREATMENT * 100 / studentCount_TOTAL}%"></div>
                                </div>
                                <fmt:formatNumber value="${studentCount_TREATMENT}" /> (<fmt:formatNumber value="${studentCount_TREATMENT / studentCount_TOTAL}" type="percent" maxFractionDigits="1" />)
                            </c:when>
                            <c:otherwise>0</c:otherwise>
                        </c:choose>
                    </td>
                </tr>

                <tr>
                    <td>📚☑️ Literacy assessment events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyAssessmentEvents_CONTROL) * 100 / (fn:length(literacyAssessmentEvents_CONTROL) + fn:length(literacyAssessmentEvents_TREATMENT))}%"></div>
                        </div>
                        <fmt:formatNumber value="${fn:length(literacyAssessmentEvents_CONTROL)}" />
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyAssessmentEvents_TREATMENT) * 100 / (fn:length(literacyAssessmentEvents_CONTROL) + fn:length(literacyAssessmentEvents_TREATMENT))}%"></div>
                        </span>
                        <fmt:formatNumber value="${fn:length(literacyAssessmentEvents_TREATMENT)}" />
                    </td>
                </tr>

                <tr>
                    <td>📚🧠 Literacy learning events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyLearningEvents_CONTROL) * 100 / (fn:length(literacyLearningEvents_CONTROL) + fn:length(literacyLearningEvents_TREATMENT))}%"></div>
                        </div>
                        <fmt:formatNumber value="${fn:length(literacyLearningEvents_CONTROL)}" />
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(literacyLearningEvents_TREATMENT) * 100 / (fn:length(literacyLearningEvents_CONTROL) + fn:length(literacyLearningEvents_TREATMENT))}%"></div>
                        </span>
                        <fmt:formatNumber value="${fn:length(literacyLearningEvents_TREATMENT)}" />
                    </td>
                </tr>

                <tr>
                    <td>🎲☑️ Numeracy assessment events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyAssessmentEvents_CONTROL) * 100 / (fn:length(numeracyAssessmentEvents_CONTROL) + fn:length(numeracyAssessmentEvents_TREATMENT))}%"></div>
                        </div>
                        <fmt:formatNumber value="${fn:length(numeracyAssessmentEvents_CONTROL)}" />
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyAssessmentEvents_TREATMENT) * 100 / (fn:length(numeracyAssessmentEvents_CONTROL) + fn:length(numeracyAssessmentEvents_TREATMENT))}%"></div>
                        </span>
                        <fmt:formatNumber value="${fn:length(numeracyAssessmentEvents_TREATMENT)}" />
                    </td>
                </tr>

                <tr>
                    <td>🎲🧠 Numeracy learning events</td>
                    <td>
                        <div class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyLearningEvents_CONTROL) * 100 / (fn:length(numeracyLearningEvents_CONTROL) + fn:length(numeracyLearningEvents_TREATMENT))}%"></div>
                        </div>
                        <fmt:formatNumber value="${fn:length(numeracyLearningEvents_CONTROL)}" />
                    </td>
                    <td>
                        <span class="progress">
                            <div class="determinate" style="width: ${fn:length(numeracyLearningEvents_TREATMENT) * 100 / (fn:length(numeracyLearningEvents_CONTROL) + fn:length(numeracyLearningEvents_TREATMENT))}%"></div>
                        </span>
                        <fmt:formatNumber value="${fn:length(numeracyLearningEvents_TREATMENT)}" />
                    </td>
                </tr>

            </tbody>
        </table>
    </div>

    <div class="card-panel">
        <h5>
            <c:if test="${(not empty phonemicAwarenessMasteryPerDayList_TREATMENT) && (not empty phonemicAwarenessMasteryPerDayList_CONTROL)}">
                <c:set var="percentagePointGain">
                    ${(phonemicAwarenessMasteryPerDayList_TREATMENT[fn:length(phonemicAwarenessMasteryPerDayList_TREATMENT) - 1] - phonemicAwarenessMasteryPerDayList_CONTROL[fn:length(phonemicAwarenessMasteryPerDayList_CONTROL) - 1])}
                </c:set>
                <span class="right deep-purple-text text-lighten-2"><b><c:if test="${percentagePointGain >= 0}">+</c:if><fmt:formatNumber value="${percentagePointGain}" maxFractionDigits="0" />pp</b></span>
            </c:if>
            🎼 PHONEMIC_AWARENESS - Content mastery
        </h5>
        <p class="grey-text">Average of all students in each group</p>

        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
        <script src="<spring:url value='/static/js/chart-dark.js' />"></script>
        <canvas id="phonemicAwarenessMasteryChart"></canvas>
        <script>
            new Chart(document.getElementById('phonemicAwarenessMasteryChart'), {
                type: 'line',
                data: {
                    labels: [
                        <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
                    ],
                    datasets: [{
                        label: 'CONTROL',
                        data: ${phonemicAwarenessMasteryPerDayList_CONTROL},
                        backgroundColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }, {
                        label: 'TREATMENT',
                        data: ${phonemicAwarenessMasteryPerDayList_TREATMENT},
                        backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }]
                },
                options: {
                    plugins: {
                        tooltip: {
                            callbacks: {
                                label: (context) => context.dataset.label + ': ' + context.parsed.y + '%'
                            }
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: (value) => value + '%'
                            }
                        }
                    }
                }
            });
        </script>
    </div>

    <div class="card-panel">
        <h5>
            <c:if test="${(not empty masteryPerDayList_TREATMENT) && (not empty masteryPerDayList_CONTROL)}">
                <c:set var="percentagePointGain">
                    ${(masteryPerDayList_TREATMENT[fn:length(masteryPerDayList_TREATMENT) - 1] - masteryPerDayList_CONTROL[fn:length(masteryPerDayList_CONTROL) - 1])}
                </c:set>
                <span class="right deep-purple-text text-lighten-2"><b><c:if test="${percentagePointGain >= 0}">+</c:if><fmt:formatNumber value="${percentagePointGain}" maxFractionDigits="0" />pp</b></span>
            </c:if>
            🔡 LETTER_IDENTIFICATION - Content mastery
        </h5>
        <p class="grey-text">Average of all students in each group</p>

        <canvas id="overallMasteryChart"></canvas>
        <script>
            new Chart(document.getElementById('overallMasteryChart'), {
                type: 'line',
                data: {
                    labels: [
                        <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
                    ],
                    datasets: [{
                        label: 'CONTROL',
                        data: ${masteryPerDayList_CONTROL},
                        backgroundColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }, {
                        label: 'TREATMENT',
                        data: ${masteryPerDayList_TREATMENT},
                        backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }]
                },
                options: {
                    plugins: {
                        tooltip: {
                            callbacks: {
                                label: (context) => context.dataset.label + ': ' + context.parsed.y + '%'
                            }
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: (value) => value + '%'
                            }
                        }
                    }
                }
            });
        </script>
    </div>

    <div class="card-panel">
        <h5>
            <c:if test="${(not empty familiarWordReadingMasteryPerDayList_TREATMENT) && (not empty familiarWordReadingMasteryPerDayList_CONTROL)}">
                <c:set var="percentagePointGain">
                    ${(familiarWordReadingMasteryPerDayList_TREATMENT[fn:length(familiarWordReadingMasteryPerDayList_TREATMENT) - 1] - familiarWordReadingMasteryPerDayList_CONTROL[fn:length(familiarWordReadingMasteryPerDayList_CONTROL) - 1])}
                </c:set>
                <span class="right deep-purple-text text-lighten-2"><b><c:if test="${percentagePointGain >= 0}">+</c:if><fmt:formatNumber value="${percentagePointGain}" maxFractionDigits="0" />pp</b></span>
            </c:if>
            📖 FAMILIAR_WORD_READING - Content mastery
        </h5>
        <p class="grey-text">Average of all students in each group</p>

        <canvas id="familiarWordReadingMasteryChart"></canvas>
        <script>
            new Chart(document.getElementById('familiarWordReadingMasteryChart'), {
                type: 'line',
                data: {
                    labels: [
                        <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
                    ],
                    datasets: [{
                        label: 'CONTROL',
                        data: ${familiarWordReadingMasteryPerDayList_CONTROL},
                        backgroundColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }, {
                        label: 'TREATMENT',
                        data: ${familiarWordReadingMasteryPerDayList_TREATMENT},
                        backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }]
                },
                options: {
                    plugins: {
                        tooltip: {
                            callbacks: {
                                label: (context) => context.dataset.label + ': ' + context.parsed.y + '%'
                            }
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: (value) => value + '%'
                            }
                        }
                    }
                }
            });
        </script>
    </div>

    <div class="card-panel">
        <h5>
            <c:if test="${(not empty syllableNamingMasteryPerDayList_TREATMENT) && (not empty syllableNamingMasteryPerDayList_CONTROL)}">
                <c:set var="percentagePointGain">
                    ${(syllableNamingMasteryPerDayList_TREATMENT[fn:length(syllableNamingMasteryPerDayList_TREATMENT) - 1] - syllableNamingMasteryPerDayList_CONTROL[fn:length(syllableNamingMasteryPerDayList_CONTROL) - 1])}
                </c:set>
                <span class="right deep-purple-text text-lighten-2"><b><c:if test="${percentagePointGain >= 0}">+</c:if><fmt:formatNumber value="${percentagePointGain}" maxFractionDigits="0" />pp</b></span>
            </c:if>
            📖 SYLLABLE_NAMING - Content mastery
        </h5>
        <p class="grey-text">Average of all students in each group</p>

        <canvas id="syllableNamingMasteryChart"></canvas>
        <script>
            new Chart(document.getElementById('syllableNamingMasteryChart'), {
                type: 'line',
                data: {
                    labels: [
                        <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
                    ],
                    datasets: [{
                        label: 'CONTROL',
                        data: ${syllableNamingMasteryPerDayList_CONTROL},
                        backgroundColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }, {
                        label: 'TREATMENT',
                        data: ${syllableNamingMasteryPerDayList_TREATMENT},
                        backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }]
                },
                options: {
                    plugins: {
                        tooltip: {
                            callbacks: {
                                label: (context) => context.dataset.label + ': ' + context.parsed.y + '%'
                            }
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                callback: (value) => value + '%'
                            }
                        }
                    }
                }
            });
        </script>
    </div>

    <div class="card-panel">
        <h5>
            📖 ORAL_READING_FLUENCY - Words per minute
        </h5>
        <p class="grey-text">Total words read by all students in each group, divided by the total time spent reading</p>

        <canvas id="oralReadingFluencyChart"></canvas>
        <script>
            new Chart(document.getElementById('oralReadingFluencyChart'), {
                type: 'line',
                data: {
                    labels: [
                        <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
                    ],
                    datasets: [{
                        label: 'CONTROL',
                        data: ${oralReadingFluencyWpmPerDayList_CONTROL},
                        backgroundColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderWidth: 4,
                        tension: 0.4,
                        spanGaps: true
                    }, {
                        label: 'TREATMENT',
                        data: ${oralReadingFluencyWpmPerDayList_TREATMENT},
                        backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                        borderWidth: 4,
                        tension: 0.4,
                        spanGaps: true
                    }]
                },
                options: {
                    plugins: {
                        tooltip: {
                            callbacks: {
                                label: (context) => context.dataset.label + ': ' + context.parsed.y + ' wpm'
                            }
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true
                        }
                    }
                }
            });
        </script>
    </div>
</content:section>
