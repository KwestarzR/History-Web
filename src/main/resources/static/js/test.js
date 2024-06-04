document.addEventListener("DOMContentLoaded", function() {
    var openModalBtn = document.getElementById("openModalBtn");
    var closeModalBtn = document.getElementById("closeModalBtn");
    var myModal = document.getElementById("myModal");

    openModalBtn.addEventListener("click", function() {
        $(myModal).modal('show');
    });

    closeModalBtn.addEventListener("click", function() {
        $(myModal).modal('hide');
    });
});
