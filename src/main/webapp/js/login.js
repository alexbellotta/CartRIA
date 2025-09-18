/**
 * IIFE
 */
(function() {
	var form;
	if( localStorage.getItem("user") != null ){
        window.location.href = "home-page.html";
    }
    document.getElementById("errormessage").style.display = "none";
    form = document.getElementById("frmLogin");
    form.addEventListener("submit", (e) => {
		e.preventDefault();
	    if( form.checkValidity() ){
	        makeCall("POST", 'login', form, function(response){
                if ( response.readyState == XMLHttpRequest.DONE ) {
                    switch( response.status ){
                        case 200: 
                        	localStorage.setItem("user", response.responseText);
                            window.location.href = "home-page.html";
                            break;
                        case 400: 
                        	document.getElementById("errormessage").style.display = "block";
                            document.getElementById("errormessage").textContent = "Wrong username or password.";
                            break;
                        case 401:
                        	document.getElementById("errormessage").style.display = "block";
                            document.getElementById("errormessage").textContent = "Wrong username or password.";
                            break;
                        case 500: 
                        	document.getElementById("errormessage").style.display = "block";
                            document.getElementById("errormessage").textContent = "Internal server error.";
                            break;
                    }
                }
            } );
	    }else{
	        form.reportValidity();
	    }
    });

})();