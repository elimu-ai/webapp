<%-- One dropdown per mouth position. Their order is preserved, and empty ones are ignored. --%>
<c:forEach var="index" begin="0" end="2">
    <div class="input-field col s12 m4 visemeSelectField">
        <select id="visemes${index}" name="visemes" class="icons visemeSelect">
            <option value="">-- Select --</option>
            <c:forEach var="viseme" items="${visemes}">
                <option value="${viseme}" class="left" data-icon="<spring:url value='/static/img/viseme/${viseme}.svg' />" <c:if test="${viseme == sound.visemes[index]}">selected="selected"</c:if>><c:out value="${viseme}" /></option>
            </c:forEach>
        </select>
        <label for="visemes${index}">Mouth position ${index + 1}</label>
        <c:set var="selectedViseme" value="${sound.visemes[index]}" />
        <img class="visemePreview responsive-img" alt="${selectedViseme}"
             <c:choose>
                 <c:when test="${empty selectedViseme}">style="display: none;"</c:when>
                 <c:otherwise>src="<spring:url value='/static/img/viseme/${selectedViseme}.svg' />"</c:otherwise>
             </c:choose> />
    </div>
</c:forEach>

<script>
    $(function() {
        // Show a drawing of the mouth position which is selected in each dropdown
        $('select.visemeSelect').on('change', function() {
            var viseme = $(this).val();
            var preview = $(this).closest('.input-field').find('.visemePreview');
            if (viseme) {
                var iconUrl = $(this).find('option:selected').attr('data-icon');
                preview.attr({ src: iconUrl, alt: viseme }).show();
            } else {
                preview.hide();
            }
        });
    });
</script>
