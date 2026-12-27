<content:title>
    🔢 ONE_TO_ONE_CORRESPONDENCE
</content:title>

<content:section cssId="studentOneToOneCorrespondencePage">
    <h4><content:gettitle /></h4>

    <div class="card-panel">
        <h5>Mastery per number</h5>

        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
        <script src="<spring:url value='/static/js/chart-dark.js' />"></script>
        <canvas id="chart"></canvas>
        <script>
            const labels = [
                <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
            ];
            new Chart(document.getElementById('chart'), {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [
                    <c:forEach var="dataset" items="${datasets}">
                        {
                            label: '${dataset.key}',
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
    </div>

    <div class="card-panel">
        <h5>Assessment events (${fn:length(numeracyAssessmentEvents)})</h5>

        <table class="bordered highlight">
            <thead>
                <th><code>timestamp</code></th>
                <th><code>package_name</code></th>
                <th><code>mastery_score</code></th>
                <th><code>time_spent_ms</code></th>
                <th><code>additional_data</code></th>
            </thead>
            <tbody>
                <c:forEach var="numeracyAssessmentEvent" items="${numeracyAssessmentEvents}">
                    <tr>
                        <td>
                            <fmt:formatDate value="${numeracyAssessmentEvent.timestamp.time}" pattern="yyyy-MM-dd HH:mm:ss" />
                        </td>
                        <td>
                            <code><c:out value="${numeracyAssessmentEvent.packageName}" /></code>
                            v${numeracyAssessmentEvent.formattedPackageVersion}
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${numeracyAssessmentEvent.masteryScore != null && numeracyAssessmentEvent.masteryScore < 0.5}">
                                    <span data-badge-caption="${numeracyAssessmentEvent.masteryScore}" class="new badge orange darken-2"></span>
                                </c:when>
                                <c:otherwise>
                                    <span data-badge-caption="${numeracyAssessmentEvent.masteryScore}" class="new badge blue lighten-2"></span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <fmt:formatNumber value="${numeracyAssessmentEvent.timeSpentMs}" />
                        </td>
                        <td>
                            <code><c:out value="${numeracyAssessmentEvent.additionalData}" /></code>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card-panel">
        <h5>Learning events (${fn:length(numeracyLearningEvents)})</h5>

        <table class="bordered highlight">
            <thead>
                <th><code>timestamp</code></th>
                <th><code>package_name</code></th>
                <th><code>additional_data</code></th>
            </thead>
            <tbody>
                <c:forEach var="numeracyLearningEvent" items="${numeracyLearningEvents}">
                    <tr>
                        <td>
                            <fmt:formatDate value="${numeracyLearningEvent.timestamp.time}" pattern="yyyy-MM-dd HH:mm:ss" />
                        </td>
                        <td>
                            <code><c:out value="${numeracyLearningEvent.packageName}" /></code>
                            v${numeracyLearningEvent.formattedPackageVersion}
                        </td>
                        <td>
                            <code><c:out value="${numeracyLearningEvent.additionalData}" /></code>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</content:section>
