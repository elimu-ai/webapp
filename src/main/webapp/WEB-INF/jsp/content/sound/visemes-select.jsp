<%-- One dropdown per mouth position. Their order is preserved, and empty ones are ignored. --%>
<c:forEach var="index" begin="0" end="2">
    <div class="input-field col s12 m4">
        <select id="visemes${index}" name="visemes">
            <option value="">-- Select --</option>
            <c:forEach var="viseme" items="${visemes}">
                <option value="${viseme}" <c:if test="${viseme == sound.visemes[index]}">selected="selected"</c:if>><c:out value="${viseme}" /></option>
            </c:forEach>
        </select>
        <label for="visemes${index}">Mouth position ${index + 1}</label>
    </div>
</c:forEach>
