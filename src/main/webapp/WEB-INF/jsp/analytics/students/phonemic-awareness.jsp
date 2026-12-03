<content:title>
    🎓 Student #${student.id} - PHONEMIC_AWARENESS
</content:title>

<content:section cssId="studentPhonemicAwarenessPage">
    <p>
        <a href="<spring:url value='/analytics/students/${student.id}' />">&larr; Student #${student.id}</a>
    </p>

    <h5>Literacy assessment events (${fn:length(literacyAssessmentEvents)})</h5>
    <div class="card-panel">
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
                        </td>
                        <td>
                            ${literacyAssessmentEvent.masteryScore}
                        </td>
                        <td>
                            ${literacyAssessmentEvent.timeSpentMs}
                        </td>
                        <td>
                            <code><c:out value="${literacyAssessmentEvent.additionalData}" /></code>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</content:section>
