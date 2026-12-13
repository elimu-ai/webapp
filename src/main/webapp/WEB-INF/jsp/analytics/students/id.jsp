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
    <div class="col s5 m7 l8">
        <div class="card-panel">
            <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
            <script>
                Chart.defaults.scales.linear.beginAtZero = true;
            </script>
            <canvas id="chart"></canvas>
            <script>
                var ctx = document.getElementById('chart');
                var data = {
                    labels: ['Words', 'Videos'],
                    datasets: [
                        {
                            data: [${fn:length(wordLearningEvents)}, ${fn:length(videoLearningEvents)}],
                            label: 'Learning events',
                            backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                            tension: 0.5
                        }
                    ]
                };
                var options = {};
                new Chart(ctx, {
                    type: 'radar',
                    data: data,
                    options: options
                });
            </script>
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
                                ${numeracySkill}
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
    
    <h5 style="margin-top: 1em;">🔤 Words</h5>
    <div class="card-panel">
        <a id="exportWordLearningEventsToCsvButton" class="right btn waves-effect waves-light grey-text white" 
           href="<spring:url value='/analytics/students/${student.id}/word-learning-events.csv' />">
            Export to CSV<i class="material-icons right">vertical_align_bottom</i>
        </a>
        <script>
            $(function() {
                $('#exportWordLearningEventsToCsvButton').click(function() {
                    console.info('#exportWordLearningEventsToCsvButton click');
                    Materialize.toast('Preparing CSV file. Please wait...', 4000, 'rounded');
                });
            });
        </script>
        <h5>Word learning events (${fn:length(wordLearningEvents)})</h5>
        <canvas id="wordChart"></canvas>
        <script>
            const wordLabels = [
                <c:forEach var="week" items="${weekList}">'${week}',</c:forEach>
            ];
            const wordData = {
                labels: wordLabels,
                datasets: [{
                    data: <c:out value="${wordEventCountList}" />,
                    label: 'Word learning events',
                    backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                    borderColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                    tension: 0.5,
                    fill: true
                }]
            };
            const wordConfig = {
                type: 'line',
                data: wordData,
                options: {}
            };
            var wordCtx = document.getElementById('wordChart');
            new Chart(wordCtx, wordConfig);
        </script>
        <table class="bordered highlight">
            <thead>
                <th>timestamp</th>
                <th>package_name</th>
                <th>word_text</th>
                <th>word_id</th>
                <th>ℹ️</th>
            </thead>
            <tbody>
                <c:forEach var="i" begin="0" end="4">
                    <c:set var="wordLearningEvent" value="${wordLearningEvents[fn:length(wordLearningEvents) - 1 - i]}" />
                    <tr>
                        <td>
                            <fmt:formatDate value="${wordLearningEvent.timestamp.time}" pattern="yyyy-MM-dd HH:mm:ss" />
                        </td>
                        <td>
                            <code>${wordLearningEvent.packageName}</code>
                        </td>
                        <td>
                            "${wordLearningEvent.wordText}"
                        </td>
                        <td>
                            <%--
                            ${wordLearningEvent.wordId}
                            TODO: https://github.com/elimu-ai/webapp/issues/2113
                            --%>
                        </td>
                        <td>
                            <code>${wordLearningEvent.additionalData}</code>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
    <div style="clear: both;"></div>

    <h5 style="margin-top: 1em;">🎬 Videos</h5>
    <div class="card-panel">
        <a id="exportVideoLearningEventsToCsvButton" class="right btn waves-effect waves-light grey-text white" 
           href="<spring:url value='/analytics/students/${student.id}/video-learning-events.csv' />">
            Export to CSV<i class="material-icons right">vertical_align_bottom</i>
        </a>
        <script>
            $(function() {
                $('#exportVideoLearningEventsToCsvButton').click(function() {
                    console.info('#exportVideoLearningEventsToCsvButton click');
                    Materialize.toast('Preparing CSV file. Please wait...', 4000, 'rounded');
                });
            });
        </script>

        <h5>Video learning events (${fn:length(videoLearningEvents)})</h5>
        <canvas id="videoChart"></canvas>
        <script>
            const videoLabels = [
                <c:forEach var="week" items="${weekList}">'${week}',</c:forEach>
            ];
            const videoData = {
                labels: videoLabels,
                datasets: [{
                    data: <c:out value="${videoEventCountList}" />,
                    label: 'Video learning events',
                    backgroundColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                    borderColor: 'rgba(149,117,205, 0.5)', // #9575cd deep-purple lighten-2
                    tension: 0.5,
                    fill: true
                }]
            };
            const videoConfig = {
                type: 'line',
                data: videoData,
                options: {}
            };
            var videoCtx = document.getElementById('videoChart');
            new Chart(videoCtx, videoConfig);
        </script>

        <table class="bordered highlight">
            <thead>
                <th>timestamp</th>
                <th>package_name</th>
                <th>video_title</th>
                <th>video_id</th>
                <th>ℹ️</th>
            </thead>
            <tbody>
                <c:forEach var="i" begin="0" end="4">
                    <c:set var="videoLearningEvent" value="${videoLearningEvents[fn:length(videoLearningEvents) - 1 - i]}" />
                    <tr>
                        <td>
                            <fmt:formatDate value="${videoLearningEvent.timestamp.time}" pattern="yyyy-MM-dd HH:mm:ss" />
                        </td>
                        <td>
                            <code>${videoLearningEvent.packageName}</code>
                        </td>
                        <td>
                            "${videoLearningEvent.videoTitle}"
                        </td>
                        <td>
                            ${videoLearningEvent.videoId}
                        </td>
                        <td>
                            <code>${videoLearningEvent.additionalData}</code>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</content:section>
