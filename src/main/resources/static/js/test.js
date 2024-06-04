document.addEventListener("DOMContentLoaded", function() {
    let openModalBtn = document.getElementById("openModalBtn");
    let closeModalBtn = document.getElementById("closeModalBtn");
    let myModal = document.getElementById("myModal");
    let profileImageSelection = document.getElementById("profileImageSelection");
    let imagePickerContainer = document.getElementById("imagePickerContainer");
    let imageContainer = document.getElementById("imageContainer");
    let prevPageBtn = document.getElementById("prevPageBtn");
    let nextPageBtn = document.getElementById("nextPageBtn");
    let addImageBtn = document.getElementById("addImageBtn");
    let locationForm = document.getElementById("locationForm");

    let imageIds = [];
    let currentPage = 0;
    const imagesPerPage = 2;
    let selectedImageId = null;

    function fetchImageIds() {
        $.getJSON('/api/images/ids', function(data) {
            imageIds = data;
            currentPage = 0; // Reset to first page whenever new IDs are fetched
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
        let img = document.createElement('img');
        img.src = `/api/images/${id}`;
        img.className = 'image-item';
        img.dataset.id = id;
        img.addEventListener('click', function() {
            selectedImageId = id;
            imagePickerContainer.style.display = 'none';
        });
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
        imagePickerContainer.style.display = 'flex';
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

    locationForm.addEventListener("submit", function(event) {
        event.preventDefault();

        if (!validateForm()) {
            return;
        }

        let formData = new FormData(locationForm);
        let formObject = {};

        formData.forEach(function(value, key) {
            formObject[key] = value;
        });

        formObject.profileImage = selectedImageId;
        formObject.imageGallery = null;

        $.ajax({
            url: locationForm.action,
            type: locationForm.method,
            contentType: "application/json",
            data: JSON.stringify(formObject),
            success: function(response) {
                console.log("Form submitted successfully:", response);
                $(myModal).modal('hide'); // Hide modal on success
            },
            error: function(xhr, status, error) {
                console.error("Error submitting form:", error);
                if (xhr.status === 409) {
                    alert("URL already exists. Please use a different URL."); // Conflict status (409) for URL already exists
                } else {
                    alert("Failed to save data. Please try again."); // Default error handling
                }
            }
        });
    });

    function validateForm() {
        let idUrl = locationForm.querySelector('#idUrl').value;
        let latitude = locationForm.querySelector('#latitude').value;
        let longitude = locationForm.querySelector('#longitude').value;

        // Validate URL (no spaces and only small letters)
        if (!/^[a-z0-9_-]+$/.test(idUrl)) {
            alert("URL must contain only lowercase letters, numbers, '-' and '_' characters.");
            return false;
        }

        // Validate latitude and longitude (only numbers)
        if (isNaN(latitude) || isNaN(longitude)) {
            alert("Latitude and Longitude must be numeric values.");
            return false;
        }

        return true;
    }

});
