<content:title>
    Sounds (${fn:length(sounds)})
</content:title>

<content:section cssId="soundListPage">
    <div class="section row">
        <a id="exportToCsvButton" class="right btn waves-effect waves-light grey-text white" 
           href="<spring:url value='/content/sound/list/sounds.csv' />">
            Export to CSV<i class="material-icons right">vertical_align_bottom</i>
        </a>
        <script>
            $(function() {
                $('#exportToCsvButton').click(function() {
                    console.info('#exportToCsvButton click');
                    M.toast({html: 'Preparing CSV file. Please wait...', classes: 'rounded'});
                });
            });
        </script>
        
        <p>
            To add new content, click the button below.
        </p>
    
        <c:if test="${not empty sounds}">
            <table class="bordered highlight">
                <thead>
                    <th>Usage count</th>
                    <th>IPA value</th>
                    <th>X-SAMPA value</th>
                    <th>Sound type</th>
                    <th>Mouth positions</th>
                    <th>Audio</th>
                    <th>Revision</th>
                </thead>
                <tbody>
                    <c:forEach var="sound" items="${sounds}">
                        <tr>
                            <td>
                                ${sound.usageCount}<br />
                                <div class="progress">
                                    <div class="determinate" style="width: ${sound.usageCount * 100 / maxUsageCount}%"></div>
                                </div>
                            </td>
                            <td style="font-size: 2em;">
                                <a name="${sound.id}"></a>
                                <a class="editLink" href="<spring:url value='/content/sound/edit/${sound.id}' />">/${sound.valueIpa}/</a>
                            </td>
                            <td>
                                ${sound.valueSampa}
                            </td>
                            <td>
                                ${sound.soundType}
                            </td>
                            <td>
                                <c:forEach var="viseme" items="${sound.visemes}">
                                    <img class="visemeThumbnail" src="<spring:url value='/static/img/viseme/${viseme}.svg' />" alt="${viseme}" title="${viseme}" />
                                </c:forEach>
                            </td>
                            <td>
                                <audio controls="true">
                                    <source src="<spring:url value='/static/sound/sampa_${sound.valueSampa}.wav' />" />
                                </audio>
                            </td>
                            <td>
                                <p>#${sound.revisionNumber}</p>
                                <p>
                                    <a href="<spring:url value='/content/sound/edit/${sound.id}#contribution-events' />" style="display: flex;">
                                        <span class="peerReviewStatusContainer" data-status="${sound.peerReviewStatus}">
                                            Peer-review: <code>${sound.peerReviewStatus}</code>
                                        </span>
                                    </a>
                                </p>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:if>
    </div>
    
    <c:if test="${not empty contributor}">
        <div class="fixed-action-btn" style="bottom: 2em; right: 2em;">
            <a id="createButton" href="<spring:url value='/content/sound/create' />" class="btn-floating btn-large tooltipped" data-position="left" data-tooltip="Add sound"><i class="material-icons">add</i></a>
        </div>
    </c:if>
</content:section>
