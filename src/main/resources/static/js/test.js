document.addEventListener("DOMContentLoaded", function() {
    var openModalBtn = document.getElementById("openModalBtn");
    var closeModalBtn = document.getElementById("closeModalBtn");
    var myModal = document.getElementById("myModal");
    var profileImageSelection = document.getElementById("profileImageSelection");
    var imageContainer = document.getElementById("imageContainer");
    var prevPageBtn = document.getElementById("prevPageBtn");
    var nextPageBtn = document.getElementById("nextPageBtn");
    var addImageBtn = document.getElementById("addImageBtn");

    var imageIds = [];
    var currentPage = 0;
    const imagesPerPage = 2;

    function fetchImageIds() {
        $.getJSON('/api/images/ids', function(data) {
            imageIds = data;
            currentPage = 0; // Reset to first page whenever new IDs are fetched
            displayImages();
            handlePagination();
        });
    }

    function displayImages() {
        imageContainer.innerHTML = '';
        const start = currentPage * imagesPerPage;
        const end = Math.min(start + imagesPerPage, imageIds.length);
        const idsToDisplay = imageIds.slice(start, end);

        idsToDisplay.forEach(id => {
            fetchImage(id);
        });
    }

    function fetchImage(id) {
        var img = document.createElement('img');
        img.src = `/api/images/${id}`;
        img.className = 'image-item';
        imageContainer.appendChild(img);
    }

    function handlePagination() {
        prevPageBtn.disabled = currentPage === 0;
        nextPageBtn.disabled = (currentPage + 1) * imagesPerPage >= imageIds.length;
    }

    openModalBtn.addEventListener("click", function() {
        fetchImageIds();
        $(myModal).modal('show');
    });

    closeModalBtn.addEventListener("click", function() {
        $(myModal).modal('hide');
    });

    profileImageSelection.addEventListener("click", function() {
        // Trigger fetching and displaying of images
        displayImages();
        handlePagination();
    });

    prevPageBtn.addEventListener("click", function() {
        if (currentPage > 0) {
            currentPage--;
            displayImages();
            handlePagination();
        }
    });

    nextPageBtn.addEventListener("click", function() {
        if ((currentPage + 1) * imagesPerPage < imageIds.length) {
            currentPage++;
            displayImages();
            handlePagination();
        }
    });

    addImageBtn.addEventListener("click", function() {
        // Add image functionality goes here
    });
});
