<content:title>
    📖 FAMILIAR_WORD_READING
</content:title>

<content:section cssId="studentFamiliarWordReadingPage">
    <h4><content:gettitle /></h4>

    <div class="card-panel">
        <h5>
            <span class="right deep-purple-text text-lighten-2"><b>${masteryPercentage}%</b></span>
            Content mastery
        </h5>

        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
        <script src="<spring:url value='/static/js/chart-dark.js' />"></script>
        <canvas id="overallMasteryChart"></canvas>
        <script>
            const labels = [
                <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
            ];
            new Chart(document.getElementById('overallMasteryChart'), {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [{
                        label: 'Overall mastery',
                        data: ${overallMasteryPerDayList},
                        backgroundColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                        borderWidth: 4,
                        tension: 0.4
                    }]
                },
                options: {
                    plugins: {
                        legend: {
                            display: false
                        },
                        tooltip: {
                            callbacks: {
                                label: (context) => context.parsed.y + '%'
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

        <div class="divider" style="margin: 2em 0;"></div>

        <h5>Mastery per word</h5>

        <canvas id="chart"></canvas>
        <script>
            new Chart(document.getElementById('chart'), {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [
                    <c:forEach var="dataset" items="${datasets}">
                        {
                            label: '${fn:replace(dataset.key, "'", "\\'")}',
                            data: ${dataset.value},
                            backgroundColor: 'rgba(0,0,0, 0.2)',
                            borderColor: 'rgba(${Math.floor(Math.random() * 256)},${Math.floor(Math.random() * 256)},${Math.floor(Math.random() * 256)}, 0.5)',
                            borderWidth: 4,
                            tension: 0.4
                        },
                    </c:forEach>
                        {
                            label: 'Mastery threshold',
                            data: Array(labels.length).fill(0.8),
                            backgroundColor: 'rgba(149,117,205, 0.4)', // #9575cd deep-purple lighten-2
                            borderColor: 'rgba(149,117,205, 0.4)' // #9575cd deep-purple lighten-2
                        }
                    ]
                },
                options: {
                    plugins: {
                        legend: {
                            display: false
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: true,
                            ticks: {
                                format: { style: 'percent' }
                            }
                        }
                    }
                }
            });
        </script>

        <div class="divider" style="margin: 2em 0;"></div>

        <h5>
            <c:if test="${not empty cwpmPerDayList}">
                <span class="right deep-purple-text text-lighten-2"><b><fmt:formatNumber value="${cwpmPerDayList[fn:length(cwpmPerDayList) - 1]}" maxFractionDigits="0" /> cwpm</b></span>
            </c:if>
            Correct words per minute
        </h5>

        <canvas id="cwpmChart"></canvas>
        <script>
            new Chart(document.getElementById('cwpmChart'), {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [
                        {
                            label: 'cwpm',
                            data: ${cwpmPerDayList},
                            backgroundColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                            borderColor: 'rgba(100,181,246, 0.5)', // #64b5f6 blue lighten-2
                            borderWidth: 4,
                            tension: 0.4,
                            spanGaps: true
                        },
                        {
                            label: 'Low reader',
                            data: Array(labels.length).fill(1),
                            backgroundColor: 'rgba(149, 117, 205, 0.2)', // #9575cd deep-purple lighten-2
                            borderColor: 'rgba(149, 117, 205, 0.2)' // #9575cd deep-purple lighten-2
                        },
                        {
                            label: 'Emergent reader',
                            data: Array(labels.length).fill(18),
                            backgroundColor: 'rgba(149, 117, 205, 0.3)', // #9575cd deep-purple lighten-2
                            borderColor: 'rgba(149, 117, 205, 0.3)' // #9575cd deep-purple lighten-2
                        },
                        {
                            label: 'Fluent reader',
                            data: Array(labels.length).fill(50),
                            backgroundColor: 'rgba(149,117,205, 0.4)', // #9575cd deep-purple lighten-2
                            borderColor: 'rgba(149,117,205, 0.4)' // #9575cd deep-purple lighten-2
                        }
                    ]
                },
                options: {
                    scales: {
                        y: {
                            beginAtZero: true
                        }
                    }
                }
            });
        </script>
    </div>

    <div class="card-panel">
        <h5>Assessment events (${fn:length(literacyAssessmentEvents)})</h5>

        <table class="bordered highlight">
            <thead>
                <th><code>timestamp</code></th>
                <th><code>package_name</code></th>
                <th><code>mastery_score</code></th>
                <th><code>time_spent_ms</code></th>
                <th><code>additional_data</code></th>
            </thead>
            <tbody>
                <c:forEach var="literacyAssessmentEvent" items="${literacyAssessmentEvents}">
                    <tr>
                        <td>
                            <fmt:formatDate value="${literacyAssessmentEvent.timestamp.time}" pattern="yyyy-MM-dd HH:mm:ss" />
                        </td>
                        <td>
                            <code><c:out value="${literacyAssessmentEvent.packageName}" /></code>
                            v${literacyAssessmentEvent.formattedPackageVersion}
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${literacyAssessmentEvent.masteryScore != null && literacyAssessmentEvent.masteryScore < 0.5}">
                                    <span data-badge-caption="${literacyAssessmentEvent.masteryScore}" class="new badge orange darken-2"></span>
                                </c:when>
                                <c:otherwise>
                                    <span data-badge-caption="${literacyAssessmentEvent.masteryScore}" class="new badge blue lighten-2"></span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <fmt:formatNumber value="${literacyAssessmentEvent.timeSpentMs}" />
                        </td>
                        <td>
                            <code><c:out value="${literacyAssessmentEvent.additionalData}" /></code>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card-panel">
        <h5>Learning events (${fn:length(literacyLearningEvents)})</h5>

        <table class="bordered highlight">
            <thead>
                <th><code>timestamp</code></th>
                <th><code>package_name</code></th>
                <th><code>additional_data</code></th>
            </thead>
            <tbody>
                <c:forEach var="literacyLearningEvent" items="${literacyLearningEvents}">
                    <tr>
                        <td>
                            <fmt:formatDate value="${literacyLearningEvent.timestamp.time}" pattern="yyyy-MM-dd HH:mm:ss" />
                        </td>
                        <td>
                            <code><c:out value="${literacyLearningEvent.packageName}" /></code>
                            v${literacyLearningEvent.formattedPackageVersion}
                        </td>
                        <td>
                            <code><c:out value="${literacyLearningEvent.additionalData}" /></code>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</content:section>
