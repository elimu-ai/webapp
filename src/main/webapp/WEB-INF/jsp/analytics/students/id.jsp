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
    <div class="col s12 m7 l8">
        <div class="row">
            <div class="col s12">
                <div class="card-panel">
                    <h5 class="center" style="margin-top: 0;">📚 Literacy skills</h5>
                    <div style="position: relative; height: 22em;">
                        <canvas id="literacySkillsChart"></canvas>
                    </div>
                </div>
            </div>
            <div class="col s12">
                <div class="card-panel">
                    <h5 class="center" style="margin-top: 0;">🎲 Numeracy skills</h5>
                    <div style="position: relative; height: 22em;">
                        <canvas id="numeracySkillsChart"></canvas>
                    </div>
                </div>
            </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
        <script src="<spring:url value='/static/js/chart-dark.js' />"></script>
        <script>
            function createSkillsChart(canvasId, skills, masteryPercentages, rgb) {
                new Chart(document.getElementById(canvasId), {
                    type: 'radar',
                    data: {
                        // Split on underscores, so that long skill names wrap onto multiple lines
                        labels: skills.map((skill) => skill.split('_')),
                        datasets: [{
                            data: masteryPercentages,
                            backgroundColor: 'rgba(' + rgb + ', 0.2)',
                            borderColor: 'rgba(' + rgb + ', 0.8)',
                            pointBackgroundColor: 'rgba(' + rgb + ', 0.8)',
                            borderWidth: 2,
                            tension: 0.4
                        }]
                    },
                    options: {
                        maintainAspectRatio: false,
                        plugins: {
                            legend: {
                                display: false
                            },
                            tooltip: {
                                callbacks: {
                                    title: (items) => skills[items[0].dataIndex],
                                    label: (context) => context.parsed.r + '%'
                                }
                            }
                        },
                        scales: {
                            r: {
                                min: 0,
                                max: 100,
                                ticks: {
                                    stepSize: 25,
                                    callback: (value) => value + '%'
                                },
                                pointLabels: {
                                    font: {
                                        size: 9
                                    }
                                }
                            }
                        }
                    }
                });
            }

            createSkillsChart(
                'literacySkillsChart',
                [<c:forEach var="literacySkill" items="${literacySkills}">'${literacySkill}',</c:forEach>],
                [<c:forEach var="literacySkill" items="${literacySkills}">${assessmentEventCounts[literacySkill.name()] == 0 ? 'null' : (empty masteryPercentages[literacySkill.name()] ? 0 : masteryPercentages[literacySkill.name()])},</c:forEach>],
                '102,187,106' // #66bb6a green lighten-1
            );
            createSkillsChart(
                'numeracySkillsChart',
                [<c:forEach var="numeracySkill" items="${numeracySkills}">'${numeracySkill}',</c:forEach>],
                [<c:forEach var="numeracySkill" items="${numeracySkills}">${assessmentEventCounts[numeracySkill.name()] == 0 ? 'null' : 0},</c:forEach>],
                '66,165,245' // #42a5f5 blue lighten-1
            );
        </script>
    </div>
    <div style="clear: both;"></div>

    <div class="col s6">
        <h5 style="margin-top: 1em;">📚 Literacy skills</h5>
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
                                <c:choose>
                                    <c:when test="${assessmentEventCounts[literacySkill.name()] == 0}">No data</c:when>
                                    <c:otherwise>${masteryPercentage}%</c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:if test="${assessmentEventCounts[literacySkill.name()] > 0}">
                                    <div class="progress">
                                        <div class="determinate" style="width: ${masteryPercentage}%"></div>
                                    </div>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <div class="col s6">
        <h5 style="margin-top: 1em;">🎲 Numeracy skills</h5>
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
                                <c:choose>
                                    <c:when test="${assessmentEventCounts[numeracySkill.name()] == 0}">No data</c:when>
                                    <c:otherwise>0%</c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:if test="${assessmentEventCounts[numeracySkill.name()] > 0}">
                                    <div class="progress">
                                        <div class="determinate" style="width: 0%"></div>
                                    </div>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <div style="clear: both;"></div>

    <div class="col s12">
        <h5 style="margin-top: 1em;">📚☑️ Literacy assessment events per day</h5>
        <div class="card-panel">
            <div style="position: relative; height: 22em;">
                <canvas id="literacyAssessmentEventsChart"></canvas>
            </div>
        </div>
    </div>
    <script>
        new Chart(document.getElementById('literacyAssessmentEventsChart'), {
            type: 'line',
            data: {
                labels: [<c:forEach var="day" items="${dayList}">'${day}',</c:forEach>],
                datasets: [{
                    label: 'Incorrect',
                    data: ${masteryScore0CountPerDayList},
                    backgroundColor: 'rgba(56,142,60, 0.5)', // #388e3c green darken-2
                    borderColor: 'rgba(56,142,60, 0.8)', // #388e3c green darken-2
                    borderWidth: 2,
                    tension: 0.4,
                    fill: 'origin'
                }, {
                    label: 'Correct',
                    data: ${masteryScore1CountPerDayList},
                    backgroundColor: 'rgba(102,187,106, 0.5)', // #66bb6a green lighten-1
                    borderColor: 'rgba(102,187,106, 0.8)', // #66bb6a green lighten-1
                    borderWidth: 2,
                    tension: 0.4,
                    fill: '-1'
                }]
            },
            options: {
                maintainAspectRatio: false,
                interaction: {
                    mode: 'index',
                    intersect: false
                },
                scales: {
                    y: {
                        stacked: true,
                        beginAtZero: true,
                        ticks: {
                            precision: 0
                        }
                    }
                }
            }
        });
    </script>

    <div class="col s12">
        <h5 style="margin-top: 1em;">📚🧠 Literacy learning events per day</h5>
        <div class="card-panel">
            <div style="position: relative; height: 22em;">
                <canvas id="literacyLearningEventsChart"></canvas>
            </div>
        </div>
    </div>
    <script>
        new Chart(document.getElementById('literacyLearningEventsChart'), {
            type: 'line',
            data: {
                labels: [<c:forEach var="day" items="${dayList}">'${day}',</c:forEach>],
                datasets: [{
                    label: 'Learning events',
                    data: ${literacyLearningEventCountPerDayList},
                    backgroundColor: 'rgba(102,187,106, 0.5)', // #66bb6a green lighten-1
                    borderColor: 'rgba(102,187,106, 0.8)', // #66bb6a green lighten-1
                    borderWidth: 2,
                    tension: 0.4,
                    fill: 'origin'
                }]
            },
            options: {
                maintainAspectRatio: false,
                interaction: {
                    mode: 'index',
                    intersect: false
                },
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            precision: 0
                        }
                    }
                }
            }
        });
    </script>

    <div class="col s12">
        <h5 style="margin-top: 1em;">🎲☑️ Numeracy assessment events per day</h5>
        <div class="card-panel">
            <div style="position: relative; height: 22em;">
                <canvas id="numeracyAssessmentEventsChart"></canvas>
            </div>
        </div>
    </div>
    <script>
        new Chart(document.getElementById('numeracyAssessmentEventsChart'), {
            type: 'line',
            data: {
                labels: [<c:forEach var="day" items="${dayList}">'${day}',</c:forEach>],
                datasets: [{
                    label: 'Incorrect',
                    data: ${numeracyMasteryScore0CountPerDayList},
                    backgroundColor: 'rgba(25,118,210, 0.5)', // #1976d2 blue darken-2
                    borderColor: 'rgba(25,118,210, 0.8)', // #1976d2 blue darken-2
                    borderWidth: 2,
                    tension: 0.4,
                    fill: 'origin'
                }, {
                    label: 'Correct',
                    data: ${numeracyMasteryScore1CountPerDayList},
                    backgroundColor: 'rgba(66,165,245, 0.5)', // #42a5f5 blue lighten-1
                    borderColor: 'rgba(66,165,245, 0.8)', // #42a5f5 blue lighten-1
                    borderWidth: 2,
                    tension: 0.4,
                    fill: '-1'
                }]
            },
            options: {
                maintainAspectRatio: false,
                interaction: {
                    mode: 'index',
                    intersect: false
                },
                scales: {
                    y: {
                        stacked: true,
                        beginAtZero: true,
                        ticks: {
                            precision: 0
                        }
                    }
                }
            }
        });
    </script>

    <div class="col s12">
        <h5 style="margin-top: 1em;">🎲🧠 Numeracy learning events per day</h5>
        <div class="card-panel">
            <div style="position: relative; height: 22em;">
                <canvas id="numeracyLearningEventsChart"></canvas>
            </div>
        </div>
    </div>
    <script>
        new Chart(document.getElementById('numeracyLearningEventsChart'), {
            type: 'line',
            data: {
                labels: [<c:forEach var="day" items="${dayList}">'${day}',</c:forEach>],
                datasets: [{
                    label: 'Learning events',
                    data: ${numeracyLearningEventCountPerDayList},
                    backgroundColor: 'rgba(66,165,245, 0.5)', // #42a5f5 blue lighten-1
                    borderColor: 'rgba(66,165,245, 0.8)', // #42a5f5 blue lighten-1
                    borderWidth: 2,
                    tension: 0.4,
                    fill: 'origin'
                }]
            },
            options: {
                maintainAspectRatio: false,
                interaction: {
                    mode: 'index',
                    intersect: false
                },
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            precision: 0
                        }
                    }
                }
            }
        });
    </script>
</content:section>
