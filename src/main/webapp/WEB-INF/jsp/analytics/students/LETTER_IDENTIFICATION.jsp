<content:title>
    🎓 Student #${student.id} - LETTER_IDENTIFICATION
</content:title>

<content:section cssId="studentLetterIdentificationPage">
    

    <h5>LETTER_IDENTIFICATION assessment events (${fn:length(literacyAssessmentEvents)})</h5>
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
