    window.onscroll = function() {
        var navBar = document.querySelector('.navbar');
        if (window.scrollY > 700) {
            navBar.classList.add('scrolled');
        } else {
            navBar.classList.remove('scrolled');
        }
}
