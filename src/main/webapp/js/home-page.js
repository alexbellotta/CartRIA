/**********Check if user is already logged********/
if( localStorage.getItem("user") == null ){
    logout();
}

/**Variables for every page in the application**/
let home, search, cart, orders;
let pageOrchestrator = new PageOrchestrator();

/**Called at first page loading to check if user is logged**/
window.addEventListener('load', function(){
	pageOrchestrator.start();
    if( localStorage.getItem("user") == null ){
		logout()
	}else{
		start();
	}
});

/**
 * Logout function
 */
function logout(){
    makeCall("POST", 'logout', null, function(response){
    	if( response.readyState === XMLHttpRequest.DONE ){
            localStorage.clear();
            window.location.href = "login.html";
        }
    } );
}	

/**
 * Home page load function
 */
function start(){
    pageOrchestrator.showHome();
}

/**
 * Manages the navigation through the pages
 */
function PageOrchestrator(){
    this.container = document.getElementById('container');
    this.start = function(){
        const self = this;
        home = new Home(this.container);
        search = new Search(this.container);
        cart = new Cart(this.container);
        orders = new Orders(this.container);
        document.getElementById("aCart").onclick = function(){
            self.hide();
            self.showcart();
        };
        document.getElementById("aOrders").onclick = function(){
            self.hide();
            self.showorders();
        };
        document.getElementById("aHome").onclick = function(){
            self.hide();
            self.showHome();
        };
        document.getElementById("btnLogout").addEventListener("click", function(){
            logout();
    	});
        self.hide();
    }
    this.hide = function(){
        this.container.innerHTML = "";
    }
    this.showHome = function(){
        this.hide();
        if( localStorage.getItem("user") == null ){
    		logout();
    	}else{
    		home.show();
    	}
    }
    this.showcart = function(){
        this.hide();
        if( localStorage.getItem("user") == null ){
    		logout();
    	}else{
    		cart.show();
    	}
    }
    this.showorders = function(){
        this.hide();
        if( localStorage.getItem("user") == null ){
    		logout();
    	}else{
    		orders.show();
    	}
    }
}

/**
 * Manage the Home page
 */
function Home(container){
    this.container = container;
    /**
	 * Build the home page, with navbar and logout button.
	 * Makes the call to the servlet LastViewed, to show the 
	 * last 5 products seen by the user.
	 */
    this.show = function(){
        let self = this;
        let divSearch = document.querySelector('.searchForm');
		if( !divSearch ){
			divSearch = document.createElement('div');
            divSearch.classList.add("searchForm");
            document.getElementById("navbar").insertBefore(divSearch, document.getElementById("btnLogout"));
            let formSearch = document.createElement('form');
            formSearch.action = "#";
            formSearch.id = "resultsForm";
            divSearch.appendChild(formSearch);
            let inputSearch = document.createElement('input');
            inputSearch.type = "text";
            inputSearch.placeholder = "Search...";
            inputSearch.name = "queryString";
            inputSearch.required = true;
            formSearch.appendChild(inputSearch);
            formSearch.addEventListener("submit", search.search);
        }
        makeCall("GET", "lastviewed", null, function(response){
            if( response.readyState === XMLHttpRequest.DONE ){
                switch( response.status ){
                    case 200:
                        self.showLastViewed(response);
                        break;
                    case 401:
                        alert("You are not logged.\nYou will return at login page.\n");
                        logout();
                        break;
                    case 500: 
                        alert("Error in server.\nYou will return at home page.");
                        logout()
                        break;
                    default:
                        alert("Unknown error.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                }
            }
        })
    }
    /**
	 * Actually build the container with the last 5 products seen
	 * using the response from the LastViewed servlet call.
	 */
    this.showLastViewed = function(response){
		console.log("LastViewed servlet response(Home()->showLastViewed()):")
        let products;
        try{
            products = JSON.parse(response.responseText);
            console.log("Last seen:");
            console.log(products);
        } catch(e) {
            alert("Error parsing products JSON from server: " + e);
            return;
        }
        if( products.length == 0 ){
            let noProductsSeen = document.createElement('h2');
            noProductsSeen.classList.add("custom-page-messages");
            noProductsSeen.textContent = "You haven't seen anything yet...";
            this.container.appendChild(noProductsSeen);
        }else{
            let title = document.createElement('h2');
            title.classList.add("custom-page-messages");
            title.textContent = "You have seen recently: ";
            this.container.appendChild(title);
            let divContainer = document.createElement('div');
            divContainer.classList.add("card-container");
            this.container.appendChild(divContainer);
            for( let i=0; i<products.length; i++ ){
                let card = document.createElement('div');
                card.classList.add("card");
                divContainer.appendChild(card);
                let img = document.createElement('img');
                img.src = products[i].photo;
                img.classList.add('card-img-top');
                card.appendChild(img);
                let cardBody = document.createElement('div');
                cardBody.classList.add("card-body");
                card.appendChild(cardBody);
                let nomeParag = document.createElement('p');
                nomeParag.textContent = products[i].name;
                cardBody.appendChild(nomeParag);
            }
        }

    }

}

/**
 * Manage the search field functionalities.
 */
function Search(container){
    this.containter = container;
    const self = this;
    /**
	 * Makes the call to the Results servlet.
	 */
    this.search = function(e){
        e.preventDefault();
        self.containter.innerHTML = "";
        var form = e.target;
        if( form.checkValidity() ){
            makeCall("GET", 'results?' + new URLSearchParams(new FormData(form)).toString(), null, function(response){
                if ( response.readyState === XMLHttpRequest.DONE )
                    switch( response.status ){
                        case 200: 
                            self.showResults(response);
                            break;
                        case 400: 
                        	alert("Parameter not valid, rejected by the server.\nYou will return at home page.");
                            pageOrchestrator.hide();
                            pageOrchestrator.showHome();
                            break;
                        case 401: 
                            alert("You are not logged.\nYou will return at login page.");
                            logout();
                            break;
                        case 500: 
                            alert("Error in the server.\nYou will return at home page.");
                            pageOrchestrator.hide();
                            pageOrchestrator.showHome();
                            break;
                        default:
                            alert("Unknown error.");
                            pageOrchestrator.hide();
                            pageOrchestrator.showHome();
                            break;
                    }
             } );      
              
       	}else{
       		form.reportValidity();
       	}
    }
    /**
	 * Actually build the Results page, using the response 
	 * from the Results servlet call.
	 * Also contains the call to the View servlet, which is called
	 * when the user opens a result to see more details.
	 */
    this.showResults = function(response){
		console.log("Results servlet response (Search()->showResults():")
		console.log(JSON.parse(response.response));
        let results;
        try {
            results = JSON.parse(response.responseText);
        } catch(e) {
            alert("Client side error during JSON parsing of the results sends by the server: " + e);
            return;
        }
        this.containter.innerHTML = "";
        if( results.length === 0 ){
            let p = document.createElement('p');
            p.textContent = "No results for the keyword inserted...";
            this.containter.appendChild(p);
            return;
        }
        let ul = document.createElement('ul');
        ul.classList.add('listview');
        for( let i = 0; i<results.length; i++ ){
            let li = document.createElement('li');
            li.classList.add('listview-row');
            let a = document.createElement('a');
            let product = document.createTextNode(results[i].firstItem.id + " - " + results[i].firstItem.name + ": " + (results[i].secondItem).toFixed(2) + " €")
            a.appendChild(product);
            a.classList.add("listview-row-title");
            li.appendChild(a);
            a.setAttribute("productId", results[i].firstItem.id);
            a.onclick = function(e){
                if( ( e.target.getAttribute("opened") === null ) || ( e.target.getAttribute("opened") === "false" ) ){
                    e.target.setAttribute("opened", true);
                    makeCall("GET", "view?productId=" + e.target.getAttribute("productId"), null, function(response){
                        if( response.readyState === XMLHttpRequest.DONE ){
                            switch( response.status ){
                                case 200:
                                    self.openDetails(e.target.parentNode, response);
                                    break;
                                case 400:
									alert("Parameter not valid, rejected by the server.\nYou will return at home page.");
                                    pageOrchestrator.hide();
                                    pageOrchestrator.showHome();
                                    break;
                                case 401:
                                    alert("You are not logged.\nYou will return at login page.")
                                    logout();
                                    break;
                                case 500:
                                    alert("Error in the server.\nYou will return at home page.");
                                    pageOrchestrator.hide();
                                    pageOrchestrator.showHome();
                                    break;
                                default:
                                    alert("Unknown error.");
                                    pageOrchestrator.hide();
                                    pageOrchestrator.showHome();
                                    return;
                            }
                        }
                    } );
                }
                else{
                    e.target.setAttribute("opened", false);
                    self.closeDetails(e.target.parentNode);
                }

            }
            ul.appendChild(li);
        }
        this.containter.appendChild(ul);
        let divModalContent = document.createElement('div')
        divModalContent.id = "myModal";
        divModalContent.classList.add('modal-content')
        divModalContent.onmouseleave = function(){
            closeModal();
        }
        this.containter.appendChild(divModalContent);
    }
    this.openDetails = function(li,response){
		console.log("View servlet response (Search()->openDetails():")
        let details;
        try{
			console.log("details:");
			console.log(details);
            details = JSON.parse(response.responseText);
        } catch(e) {
            alert("Client side error during JSON parsing of the details sends by the server: " + e);
            return;
        }
        let div = document.createElement('div');
        li.appendChild(div);
        let img = document.createElement('img');
        img.classList.add("details-image");
        img.src = details.firstItem.photo;
        div.appendChild(img);
        let p1 = document.createElement('p');
        p1.classList.add("details-titles");
        let p2 = document.createElement('p');
        p2.classList.add("details-titles");
        let p3 = document.createElement('p');
        p3.classList.add("details-titles");
        p1.textContent = details.firstItem.name;
        p2.textContent = details.firstItem.description;
        p3.textContent = details.firstItem.category;
        div.appendChild(p1);
        div.appendChild(p2);
        div.appendChild(p3);
        let table = document.createElement('table');
        div.appendChild(table);
        let tableHead = document.createElement('thead');
        table.appendChild(tableHead);
        let tableHeaderRow = document.createElement('tr');
        tableHead.appendChild(tableHeaderRow);
        let columnNames = ['Name','Rating','Price (Already discounted)','Discount','Shipment Policy','Free Shipping','Already in cart','']
        for( let i=0; i<columnNames.length; i++ ){
            let th = document.createElement('th');
            th.textContent = columnNames[i];
            tableHeaderRow.appendChild(th);
        }
        let tableBody = document.createElement('tbody');
        table.appendChild(tableBody);
        for( let i=0; i<details.secondItem.length; i++ ){
            let sellerPriceGroup = details.secondItem[i];
            let sellerRow = document.createElement('tr');
            tableBody.appendChild(sellerRow);
            let tdName = document.createElement('td');
            sellerRow.appendChild(tdName);
            tdName.textContent = sellerPriceGroup.firstItem.name;
            let tdRating = document.createElement('td');
            sellerRow.appendChild(tdRating);
            tdRating.textContent = sellerPriceGroup.firstItem.rating + " / 5.0";
            let tdPrice = document.createElement('td');
            sellerRow.appendChild(tdPrice);
            tdPrice.textContent = (sellerPriceGroup.secondItem.firstItem).toFixed(2) + ' €';
            let tdDiscount = document.createElement('td');
            sellerRow.appendChild(tdDiscount);
            tdDiscount.textContent = (sellerPriceGroup.secondItem.secondItem * 100.00).toFixed(2) + ' %';
            let tdShipmentPolicy = document.createElement('td');
            sellerRow.appendChild(tdShipmentPolicy);
            let ul = document.createElement('ul');
            tdShipmentPolicy.appendChild(ul);
            sellerPriceGroup.firstItem.shipmentPolicy.forEach( f => {
                let li = document.createElement('li');
                li.textContent = ( f.max == undefined ) ? "From " + f.min + " items " + f.price.toFixed(2) + " €" :
                    "From " + f.min + " to " + f.max + " items " + f.price.toFixed(2) + " €";
                ul.appendChild(li);
            })
            let tdFreeShipping = document.createElement('td');
            sellerRow.appendChild(tdFreeShipping);
            tdFreeShipping.textContent = sellerPriceGroup.firstItem.freeShipping == undefined ? "No free shipping" : sellerPriceGroup.firstItem.freeShipping.toFixed(2) + " €";
            let tdInCart = document.createElement('td');
            sellerRow.appendChild(tdInCart);
            tdInCart.setAttribute("sellerId", sellerPriceGroup.firstItem.id);
            tdInCart.setAttribute("productId", details.firstItem.id);
            tdInCart.textContent = "";
            tdInCart.onmouseover = function(e){
                openModal(e);
            }
            let tdAddToCart = document.createElement('td');
            sellerRow.appendChild(tdAddToCart);
            let inputQuantity = document.createElement('input');
            inputQuantity.classList.add("input-quantity");
            inputQuantity.type = 'number';
            inputQuantity.min = 0;
            inputQuantity.value = 0;
            tdAddToCart.appendChild(inputQuantity);
            let addButton = document.createElement('button');
            addButton.classList.add("add-button");
            addButton.setAttribute('sellerId', sellerPriceGroup.firstItem.id);
            addButton.setAttribute('productId', details.firstItem.id);
            addButton.textContent = "Add to cart!";
            addButton.onclick = function(e){
                let quantity = e.target.parentNode.querySelector('input').value;
                if( isNaN(quantity) || ( quantity <= 0 ) || !Number.isInteger(parseFloat(quantity)) ){
                    alert("Quantity value invalid.\nClient side control.")
                    return;
                }
                let productId = e.target.getAttribute('productId');
                let sellerId = e.target.getAttribute('sellerId');
                if( isNaN(productId) || isNaN(sellerId) || !Number.isInteger(parseFloat(productId)) || !Number.isInteger(parseFloat(sellerId)) ){
                    alert("Seller id or product id invalid.\nClient side check.");
                    return;
                }
                cart.addProduct(productId, sellerId, quantity);
                pageOrchestrator.hide();
                pageOrchestrator.showcart();

            }
            tdAddToCart.appendChild(addButton);
        }
        this.updateResults();
    }
    /**
	 * Close the details row for an opened product.
	 */
    this.closeDetails = function(li){
        let divDetails = li.querySelectorAll("div");
        if( divDetails != null ){
            divDetails.forEach( node => {li.removeChild(node)})
        }
    }
    this.updateResults = function(){
        const self = this;
        makeCall("GET", "pricelist", null, function(response){
            if( response.readyState === XMLHttpRequest.DONE ){
                switch (response.status) {
                    case 200: 
                        self.fillAlreadyInCart(response);
                        break
                    case 401: 
                        alert("You are not logged.\nYou will return at login page.");
                        logout();
                        break;
                    case 500: 
                        alert("Error in server.\nYou will return at home page.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                    default:
                        alert("Unknown error.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                }
            }
        });

    }
    /**
	 * Manages the number of items already placed in the cart
	 * by the user, of a specific seller. Also checks if a product
	 * placed in the cart actually exists and is sold from the specific seller.
	 */
    this.fillAlreadyInCart = function(response){
		console.log("PriceList servlet response (Search()->fillAlreadyInCart():")
        let priceList;
        try{
            priceList = JSON.parse(response.responseText);
            console.log("pricelist:")
            console.log(priceList);
        } catch(e) {
            alert("Client side error during the JSON parsing of the price list sent by the server:" + e);
            return;
        }
        let tds = document.querySelectorAll("td[sellerId]");
        tds.forEach( td => {
            let sAttr1 = td.getAttribute("sellerId");
            let sAttr2 = td.getAttribute("productId");
            if( isNaN(sAttr1) || isNaN(sAttr2) || !Number.isInteger(parseFloat(sAttr1)) || !Number.isInteger(parseFloat(sAttr2)) ){
                alert("Some ids are invalid.\nClient side control.");
                return;
            }
            let sellerId = parseInt(sAttr1);
            let productId = parseInt(sAttr2);
            let cartSeller = cart.getSellerCart(sellerId);
            if( cartSeller == undefined ){
                td.textContent = "No products in the cart.";
                return;
            }
            let numItems = cartSeller.productsList.reduce(function(q, product){
                return q + product.quantity;
            }, 0);
            let total = 0;
            for( let i=0; i<cartSeller.productsList.length; i++ ){
                let product = cartSeller.productsList[i];
                let productsInPriceList = priceList.filter((prod) => ( prod.productId === productId ) && ( prod.sellerId === sellerId ));
                if( productsInPriceList.length == 0 ){
                    alert("A product in the cart is not present in price list sent by the server.\nCart will be delete and you will return at the login page.");
                    localStorage.removeItem("cart");
                    logout();
                    return;
                }
                total += product.quantity * productsInPriceList[0].discountedPrice;
            }
            td.textContent = numItems + " already in cart, value: " + total.toFixed(2) + " €";
        } );
    }
    /**
	 * Manage the modal when the user passes with cursor
	 * on the info about how many products already has of a seller
	 * in the cart.
	 * Makes the call to the CartInfo servlet.
	 */
    function openModal(e){
        let modal = document.getElementById("myModal");
        /**To retrieve info about the size. */
        let rect = e.target.getBoundingClientRect();
        let cartSeller = cart.getSellerCart(e.target.getAttribute("sellerId"));
        if( cartSeller == null ){
            return;
        }
        let string = "[" + JSON.stringify(cartSeller) + "]";
        console.log("Search()->openModal()->postJsonData->parameter:")
        console.log(string);
        postJsonData("cartinfo", string, function(response){
            if( response.readyState === XMLHttpRequest.DONE ){
                switch( response.status ){
                    case 200:
                        let infocart;
                        try{
                            infocart = JSON.parse(response.responseText);
                            console.log("Response Servlet CartInfo Search()->openModal():")
                            console.log(infocart);
                        } catch (e) {
                            alert("Client side error during JSON parsing of the cart info sent by the server: " + e);
                            return;
                        }
                        Object.assign(modal.style, {
                            left: `${rect.left - 40}px`,
                            top: `${e.pageY - rect.height}px`,
                            display: 'block'
                        });
                        modal.innerHTML = "";
                        let productName = document.createElement('h4');
                        productName.textContent = infocart[0].productName;
                        modal.appendChild(productName);
                        let list = document.createElement('ul');
                        modal.appendChild(list);
                        infocart[0].productsList.forEach( p => {
                            let li = document.createElement('li');
                            li.textContent = p.productQuantity + "x " + p.productName;
                            list.appendChild(li);
                        })
                        break;
                    case 400: 
						alert("Cart invalid, rejected by the server.\nCart will be deleted and you will return at home page.")
                        localStorage.removeItem("cart");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;                	
                    case 401: 
                        alert("You are not logged.\nYou will return at login page.")
                        logout();
                        break;
                    case 500: 
                        alert("Error in server.\nYou will return at home page.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                    default:
                        alert("unknown error.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                }
            }
        }, false);

    }
    function closeModal(){
        document.getElementById("myModal").style.display = "none";
    }
}

/**
 * Manages the Cart page.
 */
function Cart(container){
    this.container = container;
    /**
	 * Manages the show of the Cart page.
	 * Calls the CartInfo servlet with postJsonData function.
	 */
    this.show = function(){
        const self = this;
        let divSearch = document.querySelector('.searchForm');
		if( divSearch )
			divSearch.remove();
        let h2 = document.createElement('h2');
        h2.classList.add("custom-page-messages");
        h2.textContent = "Your cart";
        this.container.appendChild(h2);
        let cart;
        try {
            cart = JSON.parse(localStorage.getItem("cart"));
        } catch (e) {
            alert("Error during cart's JSON.\nCart will be deleted and you will return at home page.\nClient side control.");
            localStorage.removeItem("cart");
            pageOrchestrator.hide();
            pageOrchestrator.showHome();
            return ;
        }
        if( cart === null || ( Object.keys(cart).length === 0 ) ){
            let p = document.createElement('p');
            p.classList.add("custom-page-messages");
            p.textContent = "No products in cart...";
            h2.style.display = "none";
            this.container.appendChild(p);
            return;
        }
	    postJsonData("cartinfo", cart, function(response){
	        if( response.readyState === XMLHttpRequest.DONE ){
	            switch(response.status) {
	                case 200: 
	                    self.fillCartPage(response);
	                    break;
	                case 400: 
						alert("Invalid cart, rejected by the server.\nCart will be deleted and you will return at home page.")
	                    localStorage.removeItem("cart");
	                    pageOrchestrator.hide();
	                    pageOrchestrator.showHome();
	                    break;                	
	                case 401: 
	                    alert("you are not legged.\nYou will return at login page.")
	                    logout();
	                    break;
	                case 500: 
	                    alert("Error in the server.\nYou will return at home page.");
	                    pageOrchestrator.hide();
	                    pageOrchestrator.showHome();
	                    break;
	                default:
	                    alert("Unknown error.");
	                    pageOrchestrator.hide();
	                    pageOrchestrator.showHome();
	                    break;
	            }
	        }
        });
    }
    /**
	 * Actually build the Cart page using the response from
	 * the CartInfo servlet.
	 */
    this.fillCartPage = function(response){
		console.log("CartInfo servlet response (Cart()->fillCartPage()):")
        const self = this;
		let infocart;
        try {
           	infocart = JSON.parse(response.responseText);
           	console.log("infocart:")
           	console.log(infocart);
        } catch(e) {
            alert("Client side error during the parsing of cart's info JSON sent by the server: " + e);
            return;
        }
        let ul = document.createElement('ul');
        ul.classList.add('listview');
        this.container.appendChild(ul);
        infocart.forEach( (sellerInfo) => {
            let li = document.createElement('li');
            li.classList.add('listview-row');
            ul.appendChild(li);
            let divHeading = document.createElement('div');
            divHeading.classList.add('order-heading');
            li.appendChild(divHeading);
            let h3 = document.createElement('h3');
            h3.textContent = sellerInfo.sellerName;
            divHeading.appendChild(h3);
            let orderButton = document.createElement('button');
            orderButton.textContent = "Order";
            orderButton.setAttribute('sellerId', sellerInfo.sellerId);
            orderButton.onclick = function(e){
                if(isNaN(e.target.getAttribute('sellerId')) || !Number.isInteger(parseFloat(e.target.getAttribute('sellerId'))) ){
                    alert("Seller id not valid.\nClient side check.");
                    return;
                }
                self.sendOrder(e.target.getAttribute('sellerId'))
            }
            divHeading.appendChild(orderButton);
            li.appendChild(document.createElement('br'));
            let table = document.createElement('table');
            li.appendChild(table);
            table.classList.add('order-table');
            let tableHead = document.createElement('thead');
            table.appendChild(tableHead);
            let tableHeaderRow = document.createElement('tr');
            tableHead.appendChild(tableHeaderRow);
            let columnNames = ['Name','Quantity','Price','Total']
            for( let i=0; i<columnNames.length; i++ ){
                let th = document.createElement('th');
                th.textContent = columnNames[i];
                tableHeaderRow.appendChild(th);
            }
            let tableBody = document.createElement('tbody');
            table.appendChild(tableBody);
            sellerInfo.productsList.forEach( (p) => {
                let row = document.createElement('tr');
                tableBody.appendChild(row);
                let tdName = document.createElement('td');
                row.appendChild(tdName);
                tdName.textContent = p.productName;
                let tdQuantity = document.createElement('td');
                row.appendChild(tdQuantity);
                tdQuantity.textContent = p.productQuantity;
                let tdPrice = document.createElement('td');
                row.appendChild(tdPrice);
                tdPrice.textContent = p.productPrice.toFixed(2) + " €";
                let tdTotal = document.createElement('td');
                row.appendChild(tdTotal);
                tdTotal.textContent = p.productPrice.toFixed(2)*p.productQuantity + " €";
            } );
            
        } );
    }
    /**
	 * Retrieve the actual cart saved in the session
	 * and filters it by the seller id to calculate how many itmes 
	 * of that seller there already are in the cart.
	 */
    this.getSellerCart = function(id){
        if( isNaN(id) || !Number.isInteger(parseFloat(id)) ){
            alert("Seller id invalid for the cart requested.");
            return ;
        }
        let sellerId = parseInt(id);
        let cart;
        try {
            cart = JSON.parse(localStorage.getItem("cart"));
        } catch (e) {
            alert("Error during cart's JSON parsing.");
            localStorage.removeItem("cart");
            pageOrchestrator.hide();
            pageOrchestrator.showHome();
            return ;
        }
        if( cart == null )
            cart = [];
        let cartSeller = cart.filter(o => o.sellerId == sellerId);
        if( cartSeller.length == 0 ){
            return undefined;
        }else{
			console.log("cartSeller:")
			console.log(cartSeller);
        	return cartSeller.slice()[0];
        }
    }
    /**
	 * Add a product to the cart. Also implements the logic
	 * to group together multiple products of the same seller.
	 */
    this.addProduct = function(idP, idF, q){
        if( isNaN(idP) || isNaN(idF) || isNaN(q) || !Number.isInteger(parseFloat(idP)) || !Number.isInteger(parseFloat(idF)) || !Number.isInteger(parseFloat(q)) ){
            alert("Seller id, product id or quantity invalid.");
            return;
        }
        let productId = parseInt(idP);
        let sellerId = parseInt(idF);
        let quantity = parseInt(q);
        let cart;
        try {
            cart = JSON.parse(localStorage.getItem("cart"));
        } catch (e) {
            alert("Error during cart's JSON parsing.");
            localStorage.removeItem("cart");
            pageOrchestrator.hide();
            pageOrchestrator.showHome();
            return ;
        }
        if( cart == null ){
            cart = [];
        }
        let cartSeller = cart.filter(o => o.sellerId === sellerId)[0];
        if( cartSeller == undefined ){
            let newVoice = {
                "sellerId" : sellerId,
                "productsList" : [
                    {
                        "productId" : productId,
                        "quantity" : quantity
                    }
                ]
            }
            cart.push(newVoice);
        }else{
            if( cartSeller.productsList.length == 0 ){
                let newVoice = {
                    "productId" : productId,
                    "quantity" : quantity
                }
                cartSeller.productsList.push(newVoice);
            }else{
                let product = cartSeller.productsList.filter(o => o.productId === productId)[0];
                if( product == undefined ){
                    let newVoice = {
                        "productId" : productId,
                        "quantity" : quantity
                    }
                    cartSeller.productsList.push(newVoice);
                }else{
                    product.quantity += quantity;
                }
            }
        }
        localStorage.setItem("cart", JSON.stringify(cart));
    }
    this.sendOrder = function(id){
        const self = this;
        if( isNaN(id) ){
            alert("Seller id invalid.");
            return;
        }
        let sellerId = parseInt(id);
        let cart;
        try {
            cart = JSON.parse(localStorage.getItem("cart"));
        } catch (e) {
            alert("Error during cart's JSON parsing.");
            localStorage.removeItem("cart");
            pageOrchestrator.hide();
            pageOrchestrator.showHome();
            return ;
        }
        let cartSeller = cart.filter((o) => o.sellerId === sellerId)[0];
        if( cartSeller == undefined ){
            alert("Seller id not present in the cart.");
            return;
        }
        if( ( cartSeller.productsList == null ) || ( Object.keys(cartSeller.productsList).length == 0 ) || ( cartSeller.productsList.length == 0 ) ){
            alert("This seller id has no products in the cart.");
            cart = cart.filter(o => o.sellerId != sellerId);
            localStorage.setItem(JSON.stringify(cart));
            return;
        }
        postJsonData("orders", cartSeller, function(response){
            if( response.readyState === XMLHttpRequest.DONE ){
                switch(response.status){
                    case 200: 
                        self.removeProducts(sellerId);
                        pageOrchestrator.hide();
                        pageOrchestrator.showorders();
                        break;
                    case 401: 
                        alert("You are not logged.\nYou will return at login page.");
                        logout();
                        break;
                    case 500: 
                        alert("Error in the server.\nYou will return at home page.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                    default:
                        alert("Unknown error.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                }
            }
        })

    }
    /**
	 * Remove all the products of a specific seller when the user
	 * place the order.
	 */
    this.removeProducts = function(idF){
        if( isNaN(idF) || !Number.isInteger(parseFloat(idF)) ){
            alert("Seller id not valid.");
            localStorage.removeItem("cart");
            pageOrchestrator.hide();
            pageOrchestrator.showHome();
        }
        let sellerId = parseInt(idF);
        let cart;
        try {
            cart = JSON.parse(localStorage.getItem("cart"));
        } catch (e) {
            alert("Error during cart's JSON parsing.");
            localStorage.removeItem("cart");
            pageOrchestrator.hide();
            pageOrchestrator.showHome();
            return ;
        }
        cart = cart.filter(x => x.sellerId != sellerId);
        localStorage.setItem("cart", JSON.stringify(cart));
    }
}

/**
 * Manages the Order page.
 */
function Orders(container){
    this.container = container;
    /**
	 * Makes the call to the Orders servlet.
	 */
    this.show = function(){
        const self = this;
        let divSearch = document.querySelector('.searchForm');
		if( divSearch ){
			divSearch.remove();
		}
        makeCall("GET", "orders", null, function(response){
            if( response.readyState === XMLHttpRequest.DONE ){
                switch( response.status ){
                    case 200: 
                        self.fillOrdersPage(response);
                        break;
                    case 401: 
                        alert("You are not logged.\nYou will return at login page.");
                        logout();
                        break;
                    case 500: 
                        alert("Error in the server.\nYou will return at home page.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                    default:
                        alert("Unknown error.");
                        pageOrchestrator.hide();
                        pageOrchestrator.showHome();
                        break;
                }
            }
        } );
    }
    /**
	 * Actually build the Orders page using the response
	 * from the Orders servlet call.
	 */
    this.fillOrdersPage = function(response){
		console.log("Orders servlet response (Orders()->fillOrdersPage()):")
        let orders;
        try {
            orders = JSON.parse(response.responseText);
            console.log("orders:");
            console.log(orders);
        } catch (e) {
            alert("Error during orders' JSON parsing: " + e);
            return;
        }
        if( orders.length == 0 ){
            let p = document.createElement('p');
            p.textContent = "You haven't placed orders yet...";
            this.container.appendChild(p);
            return;
        }
        let h2 = document.createElement('h2');
        h2.classList.add("custom-page-messages");
        h2.textContent = "Order's history";
        this.container.appendChild(h2);
        let resultsDiv = document.createElement('div');
        resultsDiv.classList.add("risultati");
        this.container.appendChild(resultsDiv);
        let listview = document.createElement('ul');
        listview.classList.add("listview");
        resultsDiv.appendChild(listview);
        orders.forEach( (o) => {
            let li = document.createElement('li');
            listview.appendChild(li);
            li.classList.add('listview-row');
            let h3 = document.createElement('h3');
            h3.classList.add("order-detail-text");
            li.appendChild(h3);
            h3.textContent = "Order id: " + o.id;
            let sellerP = document.createElement('p');
            sellerP.classList.add("order-detail-text");
            li.appendChild(sellerP);
            sellerP.textContent = "Seller: " + o.sellerName;
            let shipmentDateP = document.createElement('p');
            shipmentDateP.classList.add("order-detail-text");
            li.appendChild(shipmentDateP);
            shipmentDateP.textContent = o.shipmentDate == undefined ? "Not shipped yet." : "Shipment date: " + o.shipmentDate;
            let shipmentAddressP = document.createElement('p');
            shipmentAddressP.classList.add("order-detail-text");
            li.appendChild(shipmentAddressP);
            shipmentAddressP.textContent = 'Shipment address: ' + o.shipmentAddress;
            let totalP = document.createElement('p');
            totalP.classList.add("order-detail-text");
            li.appendChild(totalP);
            totalP.textContent = 'Order total (without shipment costs): ' + o.total.toFixed(2) + ' €';
            let shipmentCostsP = document.createElement('p');
            shipmentCostsP.classList.add("order-detail-text");
            li.appendChild(shipmentCostsP);
            shipmentCostsP.textContent = 'Shipment costs: ' + o.shipmentCosts.toFixed(2) + ' €';
            let productsTitle = document.createElement('h3');
            productsTitle.classList.add("order-detail-text");
            productsTitle.textContent = "Products";
            li.appendChild(productsTitle);
            let table = document.createElement('table');
            li.appendChild(table);
            let tableHead = document.createElement('thead');
            table.appendChild(tableHead);
            let tableHeaderRow = document.createElement('tr');
            tableHead.appendChild(tableHeaderRow);
            let columnNames = ['Name Product','Item Price','Quantity selected'];
            for( let i=0; i<columnNames.length; i++ ){
                let th = document.createElement('th');
                th.textContent = columnNames[i];
                tableHeaderRow.appendChild(th);
            }
            let tableBody = document.createElement('tbody');
            table.appendChild(tableBody);
            o.details.forEach( (p) => {
                let productRow = document.createElement('tr');
                tableBody.appendChild(productRow);
                let tdName = document.createElement('td');
                tdName.textContent = p.secondItem;
                productRow.appendChild(tdName);
                let tdPrice = document.createElement('td');
                tdPrice.textContent = p.firstItem.productPrice.toFixed(2) + " €";
                productRow.appendChild(tdPrice);
                let tdQuantity = document.createElement('td');
                tdQuantity.textContent = p.firstItem.quantity;
                productRow.appendChild(tdQuantity);
            })

        })

    }
}