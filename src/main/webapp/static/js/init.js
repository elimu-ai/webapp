(function($){
  $(function(){

    $('.sidenav').sidenav();
    
    $('select').formSelect();
    $('.tooltipped').tooltip({enterDelay: 50});
    $('.fixed-action-btn').floatingActionButton();
    $('.tabs').tabs();
    
//    var $toastContent = $('#errorPanel').html();
//    M.toast({html: $toastContent, displayLength: 5000});
    
    $('form').submit(function() {
        console.info('form submit');
        var $formLoadingOverlayHtml = $('#formLoadingOverlay');
        $('form').prepend($formLoadingOverlayHtml);
        $formLoadingOverlayHtml.show();
    });
  }); // end of document ready
})(jQuery); // end of jQuery name space
