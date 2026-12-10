<ul id="nav-mobile" class="side-nav">
    <li>
        <a href="<spring:url value='/' />">
            <img style="max-width: 100%; vertical-align: middle; max-height: 60%;" src="<spring:url value='/static/img/logo-text-256x78.png' />" alt="elimu.ai" />
        </a>
    </li>
    
    <li class="divider"></li>
    
    <c:choose>
        <c:when test="${empty contributor.providerIdWeb3}">
            <li>
                <a class="btn tokenButtonSideNav" href="<spring:url value='/sign-on/web3' />">
                    <svg style="width: 24px; height: 24px; top: 6px; position: relative; right: 5px;" viewBox="0 0 784.37 1277.39" xmlns:xlink="http://www.w3.org/1999/xlink" xmlns:xodm="http://www.corel.com/coreldraw/odm/2003">
                        <g>
                            <polygon fill="#343434" fill-rule="nonzero" points="392.07,0 383.5,29.11 383.5,873.74 392.07,882.29 784.13,650.54 "/>
                            <polygon fill="#8C8C8C" fill-rule="nonzero" points="392.07,0 -0,650.54 392.07,882.29 392.07,472.33 "/>
                            <polygon fill="#3C3C3B" fill-rule="nonzero" points="392.07,956.52 387.24,962.41 387.24,1263.28 392.07,1277.38 784.37,724.89 "/>
                            <polygon fill="#8C8C8C" fill-rule="nonzero" points="392.07,1277.38 392.07,956.52 -0,724.89 "/>
                            <polygon fill="#141414" fill-rule="nonzero" points="392.07,882.29 784.13,650.54 392.07,472.33 "/>
                            <polygon fill="#393939" fill-rule="nonzero" points="0,650.54 392.07,882.29 392.07,472.33 "/>
                        </g>
                    </svg>&nbsp;Connect wallet
                </a>
            </li>
        </c:when>
        <c:otherwise>
            <li>
                <c:set var="etherscanUrl" value="https://etherscan.io" />
                <c:if test="${applicationScope.configProperties['env'] != 'PROD'}">
                    <c:set var="etherscanUrl" value="https://rinkeby.etherscan.io" />
                </c:if>
                <a class="btn tokenButtonSideNav" href="${etherscanUrl}/token/0xe29797910d413281d2821d5d9a989262c8121cc2?a=${contributor.providerIdWeb3}" target="_blank">
                    <code><span id="tokenBalanceSideNav">0</span> $ELIMU</code>
                </a>
                <script>
                    $(function() {
                        var contributorAddress = '${contributor.providerIdWeb3}';
                        getBalance(contributorAddress).then(function(result) {
                            console.info('result: ' + result);

                            var tokenBalance = result / 1000000000000000000;
                            console.info('tokenBalance: ' + tokenBalance);

                            var tokenBalanceFormatted = Intl.NumberFormat().format(Math.round(tokenBalance));
                            console.info('tokenBalanceFormatted ' + tokenBalanceFormatted);

                            $('#tokenBalanceSideNav').html(tokenBalanceFormatted);
                        });
                    });
                </script>
            </li>
        </c:otherwise>
    </c:choose>
    <c:if test="${empty contributor}">
        <li><a class="btn signOnBtn" href="<spring:url value='/sign-on' />">Sign on</a></li>
    </c:if>
    
    <li class="grey-text"><b>Community</b></li>
    <li><a href="<spring:url value='/contributor/list' />"><i class="material-icons left">group</i>Contributors</a></li>
    <li><a href="https://discord.gg/9rz4XYJJDE" target="_blank"><i class="material-icons left">forum</i>Discord</a></li>
    
    <li class="divider"></li>
    
    <li class="grey-text"><b>Content</b></li>
    <li><a href="<spring:url value='/content' />"><i class="material-icons left">school</i>Educational content</a></li>
    <li class="grey-text"><b>Text</b></li>
    <li><a href="<spring:url value='/content/letter/list' />"><i class="material-icons left">text_fields</i>Letters</a></li>
    <li><a href="<spring:url value='/content/sound/list' />"><i class="material-icons left">music_note</i>Sounds</a></li>
    <li><a href="<spring:url value='/content/letter-sound/list' />"><i class="material-icons left">emoji_symbols</i>Letter-sounds</a></li>
    <li><a href="<spring:url value='/content/number/list' />"><i class="material-icons left">looks_one</i>Numbers</a></li>
    <li><a href="<spring:url value='/content/word/list' />"><i class="material-icons left">sms</i>Words</a></li>
    <li><a href="<spring:url value='/content/emoji/list' />"><i class="material-icons left">emoji_emotions</i>Emojis</a></li>
    <li class="grey-text"><b>Multimedia</b></li>
    <li><a href="<spring:url value='/content/multimedia/image/list' />"><i class="material-icons left">image</i>Images</a></li>
    <li><a href="<spring:url value='/content/storybook/list' />"><i class="material-icons left">book</i>Storybooks</a></li>
    <li><a href="<spring:url value='/content/multimedia/video/list' />"><i class="material-icons left">movie</i>Videos</a></li>
    
    <li class="divider"></li>
    
    <li class="grey-text"><b>Applications</b></li>
    <li><a href="<spring:url value='/application/list' />"><i class="material-icons left">android</i>Applications</a></li>
    <c:if test="${fn:contains(contributor.roles, 'ANALYST')}">
        <li class="divider"></li>
        <li><a href="<spring:url value='/analytics' />"><i class="material-icons left">timeline</i>Analytics</a></li>
    </c:if>
</ul>
