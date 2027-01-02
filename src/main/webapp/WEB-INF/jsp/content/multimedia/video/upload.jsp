<content:title>
    Upload
</content:title>

<content:section cssId="videoUploadPage">
    <h4><content:gettitle /></h4>
    <div class="card-panel">
        <form:form modelAttribute="video" enctype="multipart/form-data" cssStyle="position: relative;">
            <tag:formErrors modelAttribute="video" />

            <c:if test="${not empty contributor}">
                <div id="dropZone" class="col s12" style="padding: 3em; background: #F4F4F4; border: 2px dashed #CCC; border-radius: 8px;">
                    <p class="center grey-text">
                        Drag & drop your video file (H.264 encoded M4V/MP4/MOV) here, or select a file.
                    </p>
                    <div class="file-field input-field col s8 offset-s2 center">
                        <div class="btn">
                            <span>File</span>
                            <input name="bytes" id="bytes" type="file" accept=".m4v,.mp4,.mov" />
                        </div>
                        <div class="file-path-wrapper">
                            <input class="file-path validate" type="text" />
                        </div>
                    </div>
                    <script>
                        $(function() {
                            var $bytes = $('#bytes');

                            function submitForm() {
                                // Not using .show(), as the overlay needs "display: flex" to center the spinner
                                $bytes.parents('form').submit();
                                M.toast({html: 'Processing video. Please wait...', classes: 'rounded'});
                            }

                            $bytes.on('change', submitForm);

                            // Hide the overlay if the page is restored with the browser's back button
                            $(window).on('pageshow', function() {
                                $('#loadingOverlay').hide();
                            });

                            // Prevent the browser from opening a file which is dropped on the page
                            $(document).on('dragover drop', function(event) {
                                event.preventDefault();
                            });

                            $('#dropZone').on('drop', function(event) {
                                event.preventDefault();
                                var files = event.originalEvent.dataTransfer.files;
                                if ($bytes.prop('disabled') || (files.length !== 1)) {
                                    return;
                                }
                                $bytes[0].files = files;
                                submitForm();
                            });
                        });
                    </script>
                </div>
            </c:if>
            <div style="clear: both;"></div>

            <div id="loadingOverlay" class="valign-wrapper" style="display: none; position: absolute; top: 0; right: 0; bottom: 0; left: 0; z-index: 10; justify-content: center; background: rgba(255, 255, 255, 0.8);">
                <div class="preloader-wrapper big active">
                    <div class="spinner-layer spinner-blue-only">
                        <div class="circle-clipper left"><div class="circle"></div></div>
                        <div class="gap-patch"><div class="circle"></div></div>
                        <div class="circle-clipper right"><div class="circle"></div></div>
                    </div>
                </div>
            </div>
        </form:form>
    </div>
</content:section>
