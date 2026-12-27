<content:title>
    📖 ORAL_READING_FLUENCY
</content:title>

<content:section cssId="studentOralReadingFluencyPage">
    <h4><content:gettitle /></h4>

    <div class="card-panel">
        <h5>
            <c:set var="latestWpm" value="${null}" />
            <c:forEach var="wpm" items="${wpmPerDayList}">
                <c:if test="${wpm != null}">
                    <c:set var="latestWpm" value="${wpm}" />
                </c:if>
            </c:forEach>
            <c:if test="${latestWpm != null}">
                <span class="right blue-text text-lighten-2"><b><fmt:formatNumber value="${latestWpm}" maxFractionDigits="0" /> wpm</b></span>
            </c:if>
            Words per minute
        </h5>
        <p class="grey-text">Based on the time spent on each chapter when completing a storybook</p>

        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
        <script src="<spring:url value='/static/js/chart-dark.js' />"></script>
        <canvas id="wpmChart"></canvas>
        <script>
            const labels = [
                <c:forEach var="day" items="${dayList}">'${day}',</c:forEach>
            ];
            new Chart(document.getElementById('wpmChart'), {
                type: 'line',
                data: {
                    labels: labels,
                    datasets: [
                        {
                            label: 'wpm',
                            data: ${wpmPerDayList},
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
