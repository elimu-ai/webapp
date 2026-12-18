<!DOCTYPE html>
<html lang="en" data-content-language="${fn:toLowerCase(applicationScope.configProperties['content.language'])}">
    <head>
        <title><content:gettitle /> | ${fn:toLowerCase(applicationScope.configProperties['content.language'])}.elimu.ai</title>

        <meta charset="UTF-8" />

        <meta name="viewport" content="width=device-width, initial-scale=1.0" />

        <link rel="shortcut icon" href="<spring:url value='/static/img/favicon.ico' />" />
        
        <%-- CSS --%>
        <link rel="stylesheet" href="https://fonts.googleapis.com/icon?family=Material+Icons" />
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/css/materialize.min.css" />
        <link rel="stylesheet" href="<spring:url value='/static/css/styles.css' />" />
        <link rel="stylesheet" href="<spring:url value='/static/css/application/styles.css' />" />
        <link rel="stylesheet" href="<spring:url value='/static/css/dark.css' />" media="(prefers-color-scheme: dark)" />
        
        <%-- JavaScripts --%>
        <script src="<spring:url value='/static/js/jquery-3.6.0.min.js' />"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/js/materialize.min.js"></script>
        <script src="<spring:url value='/static/js/init.js' />"></script>
        <script src="<spring:url value='/static/js/difflib-0.2.4.min.js' />"></script>
        <%@ include file="/WEB-INF/jsp/error/javascript-error.jsp" %>
    </head>

    <body>
        <div id="formLoadingOverlay" style="display: none;">
            <div class="preloader-wrapper big active">
                <div class="spinner-layer spinner-blue-only">
                    <div class="circle-clipper left">
                        <div class="circle"></div>
                    </div><div class="gap-patch">
                        <div class="circle"></div>
                    </div><div class="circle-clipper right">
                        <div class="circle"></div>
                    </div>
                </div>
            </div>
        </div>
        
        <nav class="deep-purple lighten-1">
            <div class="row nav-wrapper">
                <div class="col s1">
                    <ul id="nav-mobile" class="sidenav">
                        <li>
                            <a href="<spring:url value='/' />">
                                <img style="max-width: 100%; vertical-align: middle; max-height: 60%;" src="<spring:url value='/static/img/logo-text-256x78.png' />" alt="elimu.ai" />
                            </a>
                        </li>

                        <li class="divider"></li>
                        
                        <li class="grey-text"><b>Community</b></li>
                        <li><a href="<spring:url value='/contributor/list' />"><i class="material-icons left">group</i>Contributors</a></li>
                        <li><a href="https://discord.gg/9rz4XYJJDE" target="_blank"><i class="material-icons left">forum</i>Discord</a></li>
                        
                        <li class="divider"></li>
                        
                        <li class="grey-text"><b>Educational Content</b></li>
                        <li><a href="<spring:url value='/content/letter/list' />"><i class="material-icons left">text_fields</i>Letters</a></li>
                        <li><a href="<spring:url value='/content/sound/list' />"><i class="material-icons left">music_note</i>Sounds</a></li>
                        <li><a href="<spring:url value='/content/letter-sound/list' />"><i class="material-icons left">emoji_symbols</i>Letter-sounds</a></li>
                        <li><a href="<spring:url value='/content/number/list' />"><i class="material-icons left">looks_one</i>Numbers</a></li>
                        <li><a href="<spring:url value='/content/word/list' />"><i class="material-icons left">sms</i>Words</a></li>
                        <li><a href="<spring:url value='/content/emoji/list' />"><i class="material-icons left">emoji_emotions</i>Emojis</a></li>
                        <li><a href="<spring:url value='/content/multimedia/image/list' />"><i class="material-icons left">image</i>Images</a></li>
                        <li><a href="<spring:url value='/content/storybook/list' />"><i class="material-icons left">book</i>Storybooks</a></li>
                        <li><a href="<spring:url value='/content/multimedia/video/list' />"><i class="material-icons left">movie</i>Videos</a></li>

                        <li class="divider"></li>

                        <li class="grey-text"><b>Applications</b></li>
                        <li><a href="<spring:url value='/application/list' />"><i class="material-icons left">android</i>Applications</a></li>

                        <li class="divider"></li>

                        <li class="grey-text"><b>Analytics</b></li>
                        <li><a href="<spring:url value='/analytics' />"><i class="material-icons left">bar_chart</i>Analytics</a></li>
                        <li><a href="<spring:url value='/analytics/students' />"><i class="material-icons left">school</i>Students</a></li>
                        <li><a href="<spring:url value='/analytics/research/experiments' />"><i class="material-icons left">biotech</i>Experiments</a></li>
                    </ul>
                    <a id="navButton" href="#" data-target="nav-mobile" class="sidenav-trigger show-on-large waves-effect waves-light"><i class="material-icons">dehaze</i></a>
                </div>
                <div class="col s8">
                    <c:if test="${fn:contains(pageContext.request.requestURI, '/jsp/analytics/')}">
                        <c:if test="${!fn:contains(pageContext.request.requestURI, '/jsp/analytics/main.jsp')}">
                            <a class="breadcrumb" href="<spring:url value='/analytics' />">Analytics</a>
                        </c:if>
                        <c:if test="${fn:contains(pageContext.request.requestURI, '/jsp/analytics/students/')
                                && !fn:contains(pageContext.request.requestURI, '/jsp/analytics/students/list.jsp')}">
                            <a class="breadcrumb" href="<spring:url value='/analytics/students' />">Students</a>
                        </c:if>
                        <c:if test="${fn:contains(pageContext.request.requestURI, '/jsp/analytics/research/experiments/')
                                && !fn:contains(pageContext.request.requestURI, '/jsp/analytics/research/experiments/list.jsp')}">
                            <a class="breadcrumb" href="<spring:url value='/analytics/research/experiments' />">Research experiments</a>
                        </c:if>
                        <a class="breadcrumb"><content:gettitle /></a>
                    </c:if>
                    <c:if test="${fn:contains(pageContext.request.requestURI, '/jsp/application/')}">
                        <c:if test="${!fn:contains(pageContext.request.requestURI, '/jsp/application/list.jsp')}">
                            <a class="breadcrumb" href="<spring:url value='/application/list' />">Applications</a>
                        </c:if>
                        <a class="breadcrumb"><content:gettitle /></a>
                    </c:if>
                    <c:if test="${fn:contains(pageContext.request.requestURI, '/jsp/content/')}">
                        <c:choose>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/sound/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/sound/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/sound/list' />">Sounds</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/number/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/number/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/number/list' />">Numbers</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/letter/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/letter/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/letter/list' />">Letters</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/letter-sound/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/letter-sound/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/letter-sound/list' />">Letter-sounds</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/word/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/word/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/word/list' />">Words</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/emoji/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/emoji/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/emoji/list' />">Emojis</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/multimedia/image/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/multimedia/image/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/multimedia/image/list' />">Images</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/storybook/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/storybook/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/storybook/list' />">Storybooks</a>
                            </c:when>
                            <c:when test="${fn:contains(pageContext.request.requestURI, '/content/multimedia/video/')
                                    && !fn:endsWith(pageContext.request.requestURI, '/content/multimedia/video/list.jsp')}">
                                <a class="breadcrumb" href="<spring:url value='/content/multimedia/video/list' />">Videos</a>
                            </c:when>
                        </c:choose>
                        <a class="breadcrumb"><content:gettitle /></a>
                    </c:if>
                </div>
                <div class="col s3">
                    <ul class="right">
                        <c:if test="${empty contributor}">
                            <a href="<spring:url value='/sign-on' />">Sign on</a>
                        </c:if>
                        <c:if test="${not empty contributor}">
                            <a class="dropdown-trigger" href="#!" data-target="contributorDropdown">
                                <c:set var="chipContributor" value="${contributor}" />
                                <%@ include file="/WEB-INF/jsp/contributor/chip-contributor.jsp" %>
                            </a>
                            <ul id='contributorDropdown' class='dropdown-content'>
                                <li><a href="<spring:url value='/contributor/${contributor.id}' />"><i class="material-icons left">art_track</i>My contributions</a></li>
                                <li class="divider"></li>
                                <c:if test="${empty contributor.providerIdWeb3}">
                                    <li><a href="<spring:url value='/sign-on/web3' />"><i class="material-icons left">diamond</i>Connect wallet</a></li>
                                    <li class="divider"></li>
                                </c:if>
                                <c:if test="${not empty contributor.providerIdWeb3}">
                                    <li><a href="<spring:url value='https://www.drips.network/app/${contributor.providerIdWeb3}' />"><i class="material-icons left">diamond</i>Collect rewards</a></li>
                                    <li class="divider"></li>
                                </c:if>
                                <li><a href="<spring:url value='/contributor/edit-name' />"><i class="material-icons left">mode_edit</i>Edit name</a></li>
                                <li class="divider"></li>
                                <li><a href="<spring:url value='/content/contributor/edit-email' />"><i class="material-icons left">mail</i>Edit e-mail</a></li>
                                <li class="divider"></li>
                                <li><a id="logout" href="<spring:url value='/sign-out' />"><i class="material-icons left">power_settings_new</i>Sign out</a></li>
                            </ul>
                            <script>
                                $('.dropdown-trigger').dropdown({
                                    coverTrigger: false
                                });
                            </script>
                        </c:if>
                    </ul>
                </div>
            </div>
        </nav>
                    
        <c:if test="${hasBanner}">
            <div class="section no-pad-bot" id="index-banner">
                <div class="container">
                    <content:getbanner />
                </div>
            </div>
        </c:if>

        <main id="${cssId}" class="container <c:if test="${cssClass != null}">${cssClass}</c:if>">
            <div class="section row">
                <c:choose>
                    <c:when test="${!hasAside}">
                        <div class="col s12">
                            <content:getsection />
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="col s12 m8">
                            <content:getsection />
                        </div>
                        <div class="col s12 m4">
                            <content:getaside />
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </main>

        <footer class="page-footer deep-purple lighten-1">
            <div class="container">
                <div class="row">
                    <div class="col l6 s12">
                    <h5 class="white-text">About elimu.ai</h5>
                    <p class="grey-text text-lighten-2">Our mission is to build innovative learning software that empowers out-of-school children to teach themselves basic reading📖, writing✍🏽 and math🔢 <b>within 6 months</b>.</p>
                    <p class="grey-text text-lighten-2">Read more about the project in the <a class="white-text" href="https://github.com/elimu-ai/wiki" target="_blank">Wiki</a>.</p>
                    </div>
                    <div class="col l3 offset-l1 s12 ">
                    <h5 class="white-text">Chat 💬</h5>
                    <p class="grey-text text-lighten-2">
                        Send us an <a class="white-text" href="mailto:info@elimu.ai" style="text-transform: lowercase;">E-mail</a> 
                        or chat with us directly in Discord:
                    </p>
                    <a class="btn waves-effect waves-light deep-purple lighten-2" target="_blank" href="https://discord.gg/9rz4XYJJDE">
                        Chat<i class="material-icons right">forum</i>
                    </a>
                    </div>
                    <div class="col l2 s12 right-align">
                    <h5 class="white-text">Socials</h5>
                    <ul>
                        <li><a class="white-text" href="https://twitter.com/elimu_ai" target="_blank">Twitter</a></li>
                        <li><a class="white-text" href="https://www.facebook.com/elimuai" target="_blank">Facebook</a></li>
                        <li><a class="white-text" href="https://www.instagram.com/elimu.ai" target="_blank">Instagram</a></li>
                        <li><a class="white-text" href="https://www.linkedin.com/company/elimuai" target="_blank">LinkedIn</a></li>
                        <li><a class="white-text" href="https://medium.com/elimu-ai" target="_blank">Blog</a></li>
                    </ul>
                    </div>
                </div>
            </div>
            <div class="footer-copyright">
                <div class="container">
                    <div class="row">
                    <div class="col s12 m6">
                        <a class="white-text" href="https://opensource.org/licenses/MIT">MIT License</a> &nbsp; | &nbsp; See our&nbsp;<a class="white-text" href="https://github.com/elimu-ai">code repository</a><br />
                        <a class="white-text" href="https://creativecommons.org/licenses/by/4.0/">CC BY 4.0</a> &nbsp; | &nbsp; See our&nbsp;<a class="white-text" href="<spring:url value='/content' />">content repository</a><br />
                    </div>
                    <div class="col s12 m6 right-align">
                        Languages: 
                        <c:choose>
                            <c:when test="${applicationScope.configProperties['env'] == 'DEV'}">
                                <c:forEach var="supportedLanguage" items="${applicationScope.configProperties['supported.languages']}" varStatus="status">
                                    <c:if test="${status.index > 0}">
                                        • 
                                    </c:if>
                                    <a class="white-text" href="<spring:url value='/?lang=${supportedLanguage.isoCode}' />" title="${supportedLanguage.nativeName} (${supportedLanguage.englishName})">${supportedLanguage.isoCode}</a>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="supportedLanguage" items="${applicationScope.configProperties['supported.languages']}" varStatus="status">
                                    <c:if test="${status.index > 0}">
                                        • 
                                    </c:if>
                                    <a class="white-text" href="http://${supportedLanguage.isoCode}.elimu.ai" title="${supportedLanguage.nativeName} (${supportedLanguage.englishName})">${supportedLanguage.isoCode}</a>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose><br />
                        Webapp version: <a class="white-text" href="https://github.com/elimu-ai/webapp/releases"><code>${applicationScope.configProperties['pom.version']}</code></a>
                    </div>
                    </div>
                </div>
            </div>
        </footer>
    </body>
</html>
