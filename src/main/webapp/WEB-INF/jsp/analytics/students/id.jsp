<content:title>
    🎓 Student #${student.id}
</content:title>

<content:section cssId="studentPage">
    <div class="col s7 m5 l4">
        <div class="card contributor">
            <div class="card-image">
                <img src="<spring:url value='/static/img/student-${applicationScope.configProperties["content.language"]}.png' />" />
                <span class="card-title">
                    <content:gettitle />
                </span>
            </div>
            <div class="card-content">
                <p class="grey-text">Student ID</p>
                #${student.id}<br />

                <p class="grey-text" style="margin-top: 1em;">Android ID</p>
                <code>${student.androidId}</code>
            </div>
        </div>
    </div>
    <div style="clear: both;"></div>

    <div class="col s6">
        <h5 style="margin-top: 1em;">Literacy skills</h5>
        <div class="card-panel">
            <table class="bordered highlight">
                <thead>
                    <th>Skill</th>
                    <th></th>
                    <th>Mastery</th>
                </thead>
                <tbody>
                    <c:forEach var="literacySkill" items="${literacySkills}">
                        <tr>
                            <td>
                                <c:choose>
                                    <c:when test="${literacySkill == 'PHONEMIC_AWARENESS' || literacySkill == 'LETTER_IDENTIFICATION'}">
                                        <a href="<spring:url value='/analytics/students/${student.id}/${literacySkill}' />">${literacySkill}</a>
                                    </c:when>
                                    <c:otherwise>
                                        ${literacySkill}
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <c:set var="masteryPercentage" value="${empty masteryPercentages[literacySkill.name()] ? 0 : masteryPercentages[literacySkill.name()]}" />
                            <td>
                                ${masteryPercentage}%
                            </td>
                            <td>
                                <div class="progress">
                                    <div class="determinate" style="width: ${masteryPercentage}%"></div>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <div class="col s6">
        <h5 style="margin-top: 1em;">Numeracy skills</h5>
        <div class="card-panel">
            <table class="bordered highlight">
                <thead>
                    <th>Skill</th>
                    <th></th>
                    <th>Mastery</th>
                </thead>
                <tbody>
                    <c:forEach var="numeracySkill" items="${numeracySkills}">
                        <tr>
                            <td>
                                <c:choose>
                                    <c:when test="${numeracySkill == 'ORAL_COUNTING'}">
                                        <a href="<spring:url value='/analytics/students/${student.id}/${numeracySkill}' />">${numeracySkill}</a>
                                    </c:when>
                                    <c:otherwise>
                                        ${numeracySkill}
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                0%
                            </td>
                            <td>
                                <div class="progress">
                                    <div class="determinate" style="width: 0%"></div>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <div style="clear: both;"></div>
</content:section>
