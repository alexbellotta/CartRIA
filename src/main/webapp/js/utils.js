/**
 * Sends HTTP request with method specified by the url paramter.
 */
function makeCall(method, url, form, callback, reset = true) {
    var request = new XMLHttpRequest();
    request.onreadystatechange = function() {
        callback(request)
    };
    request.open(method, url);
    if( form != null ){
    	request.send(new FormData(form));
    }else{
    	request.send();
   	}
    if( ( form !== null ) && ( reset === true ) ){
        form.reset();
    }
}

/**
 * Sends HTTP post request
 */
function postJsonData(url, obj, callback, toBeStringified = true) {
    var request = new XMLHttpRequest();
    request.onreadystatechange = function() {
        callback(request)
    };
    request.open("POST", url);
	request.setRequestHeader("Content-Type", "application/json");
    if( toBeStringified ){
    	request.send(JSON.stringify(obj));
    }else{
    	request.send(obj);
   	}
}

