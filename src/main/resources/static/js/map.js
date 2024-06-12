let map;
let saveMarker = null;
let markers = [];
let locationButton = null;
let gpsButton = null;
let profileImage = null;
let locationSelector = null;


let closeModalBtn = null;
let locationModal = null;
let profileImageSelection = null;
let imageGallerySelection = null;
let imagePickerContainer = null;
let imageContainer = null;
let prevPageBtn = null;
let nextPageBtn = null;
let addImageBtn = null;
let imageUploadInput = null;
let locationForm = null;

let imageIds = [];
let currentPage = 0;
const imagesPerPage = 2;

let selectedImageId = null;
let selectedMultipleImageIds = [];
let ifMultipleImages = false;
let imageElements = [];

let directionsService;
let directionsRenderer;

function initMap() {
    const mapOptions = {
        center: {lat: 52.4064, lng: 16.9252},
        zoom: 13,
        mapTypeId: 'roadmap',
        zoomControl: true,
        scaleControl: true,
        styles: [
            { elementType: "geometry", stylers: [{ color: "#242f3e" }] },
            { elementType: "labels.text.stroke", stylers: [{ color: "#242f3e" }] },
            { elementType: "labels.text.fill", stylers: [{ color: "#746855" }] },
            {
                featureType: "administrative.locality",
                elementType: "labels.text.fill",
                stylers: [{ color: "#d59563" }],
            },
            {
                featureType: "poi",
                elementType: "labels.text.fill",
                stylers: [{ color: "#d59563" }],
            },
            {
                featureType: "poi.park",
                elementType: "geometry",
                stylers: [{ color: "#263c3f" }],
            },
            {
                featureType: "poi.park",
                elementType: "labels.text.fill",
                stylers: [{ color: "#6b9a76" }],
            },
            {
                featureType: "road",
                elementType: "geometry",
                stylers: [{ color: "#38414e" }],
            },
            {
                featureType: "road",
                elementType: "geometry.stroke",
                stylers: [{ color: "#212a37" }],
            },
            {
                featureType: "road",
                elementType: "labels.text.fill",
                stylers: [{ color: "#9ca5b3" }],
            },
            {
                featureType: "road.highway",
                elementType: "geometry",
                stylers: [{ color: "#746855" }],
            },
            {
                featureType: "road.highway",
                elementType: "geometry.stroke",
                stylers: [{ color: "#1f2835" }],
            },
            {
                featureType: "road.highway",
                elementType: "labels.text.fill",
                stylers: [{ color: "#f3d19c" }],
            },
            {
                featureType: "transit",
                elementType: "geometry",
                stylers: [{ color: "#2f3948" }],
            },
            {
                featureType: "transit.station",
                elementType: "labels.text.fill",
                stylers: [{ color: "#d59563" }],
            },
            {
                featureType: "water",
                elementType: "geometry",
                stylers: [{ color: "#17263c" }],
            },
            {
                featureType: "water",
                elementType: "labels.text.fill",
                stylers: [{ color: "#515c6d" }],
            },
            {
                featureType: "water",
                elementType: "labels.text.stroke",
                stylers: [{ color: "#17263c" }],
            },
        ]
    };

    map = new google.maps.Map(document.getElementById('map'), mapOptions);

    directionsService = new google.maps.DirectionsService();
    directionsRenderer = new google.maps.DirectionsRenderer();
    directionsRenderer.setMap(map);

    fetch('/api/locations')
        .then(response => response.json())
        .then(locations => {
            putMarkersOnMap(locations);
        })
        .catch(error => {
            console.error('Error fetching locations: ', error);
            alert('Error fetching locations');
        })

    locationButton = document.getElementById('locationButton');
    gpsButton = document.getElementById('gpsButton');
    profileImage = document.getElementById('profileImage');
    locationSelector = document.getElementById('locationSelector');

    closeModalBtn = document.getElementById("closeModalBtn");
    locationModal = document.getElementById("locationModal");
    profileImageSelection = document.getElementById("profileImageSelection");
    imageGallerySelection = document.getElementById("imageGallerySelection");
    imagePickerContainer = document.getElementById("imagePickerContainer");
    imageContainer = document.getElementById("imageContainer");
    prevPageBtn = document.getElementById("prevPageBtn");
    nextPageBtn = document.getElementById("nextPageBtn");
    addImageBtn = document.getElementById("addImageBtn");
    imageUploadInput = document.getElementById('imageUploadInput');
    locationForm = document.getElementById("locationForm");

    map.addListener('click', mapClickerHandler);
    gpsButton.addEventListener('click', useGPSLocation);
    locationForm.addEventListener("submit", locationFormHandler);

    document.getElementById('modeSwitch').addEventListener('change', modeSwitchHandler);
    document.getElementById('lat').addEventListener('input', putSaveMarkerFromTextbox);
    document.getElementById('lng').addEventListener('input', putSaveMarkerFromTextbox);

    setLocationButtonToNormal();
    setLocationSelectorToNormal();
    setModalButtons();
}

function putMarkersOnMap(locations) {
    locations.forEach(function(location) {
        putSingleMarkerOnMap(location);
    });
}

function putSingleMarkerOnMap(location) {
    const marker = new google.maps.Marker({
        position: { lat: location.latitude, lng: location.longitude },
        map: map,
        title: location.title
    });

    marker.addListener('click', function() {
        markerClickHandler(location);
    });

    markers.push({ marker, location });
}

function markerClickHandler(location) {
    printTable(location.title, location.latitude, location.longitude, location.shortDescription);
    fetchProfileImage(location.idUrl);
    setLocationSelectorToLocation(location);
}

function printTable(title, lat, lng, shortDescription) {
    document.getElementById('tableTitle').value = title;
    document.getElementById('lat').value = lat;
    document.getElementById('lng').value = lng;
    document.getElementById('shortDesc').value = shortDescription;
}

function fetchProfileImage(idUrl) {
    fetch('/api/images/profile/' + idUrl)
        .then(response => {
            if(!response.ok) {
                if (response.status == 404) {
                    throw new Error('Profile image not found');
                }
                else {
                    throw new Error('Failed to fetch profile image');
                }
            }
            return response.blob();
        })
        .then(imageBlob => {
            const imageUrl = URL.createObjectURL(imageBlob);
            profileImage.setAttribute('src', imageUrl);
        })
        .catch(error => {
            if (error.message === 'Profile image not found'){
                profileImage.setAttribute('src', '');
                alert('Profile image not found');
            }
            else {
                console.error('Error fetching profile image:', error);
                alert('Error fetching profile image');
                profileImage.setAttribute('src', '');
            }
        });
}

function setLocationSelectorToNormal() {
    // Clone the locationSelector element
    const newLocationSelector = locationSelector.cloneNode(true);
    // Replace the old locationSelector with the new one
    locationSelector.parentNode.replaceChild(newLocationSelector, locationSelector);
    // Update the reference to locationSelector
    locationSelector = newLocationSelector;

    // Update the text content and add the event listener
    locationSelector.textContent = "Wybierz lokalizację";
    locationSelector.addEventListener('click', () => alert("Najpierw wybierz lokalizację"));
}

function setLocationSelectorToLocation(location) {
    // Clone the locationSelector element
    const newLocationSelector = locationSelector.cloneNode(true);
    // Replace the old locationSelector with the new one
    locationSelector.parentNode.replaceChild(newLocationSelector, locationSelector);
    // Update the reference to locationSelector
    locationSelector = newLocationSelector;

    // Update the text content and add the event listener
    locationSelector.textContent = "Wyświetl " + location.title;
    locationSelector.addEventListener('click', () => locationSelectorHandler(location.idUrl));
}

function useGPSLocation() {
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            function(position) {
                const latLng = {
                    lat: position.coords.latitude,
                    lng: position.coords.longitude
                };
                putSaveMarker(new google.maps.LatLng(latLng.lat, latLng.lng));
            },
            function(error) {
                console.error('Error getting GPS coordinates:', error);
                alert('Error getting GPS coordinates');
            }
        );
    } else {
        alert('Geolocation is not supported by this browser.');
    }
}


function locationSelectorHandler(idUrl) {
    window.location.href = '/locations/' + idUrl;
}

function mapClickerHandler(event) {
    putSaveMarker(event.latLng);
    setLocationSelectorToNormal();
}

function putSaveMarkerFromTextbox() {
    let lat = parseFloat(document.getElementById('lat').value);
    let lng = parseFloat(document.getElementById('lng').value);
    if (isNaN(lat) || isNaN(lng)) {
        console.log("Invalid coordinates");
    }

}

function putSaveMarker(location) {
    if (saveMarker) {
        saveMarker.setPosition(location);
        profileImage.setAttribute('src', '');
    }
    else {
        saveMarker = new google.maps.Marker({
            position: location,
            map: map
        });
        saveMarker.addListener('click', function() {
            saveMarkerClickHandler(location);
        });
    }

    printTable("User Location", location.lat(), location.lng(), "");
}

function saveMarkerClickHandler(location) {
    printTable("User Location", location.lat(), location.lng(), "");
    profileImage.setAttribute('src', '');
    setLocationSelectorToNormal();
}


function locationFormHandler(event) {
    event.preventDefault();

    if (!validateForm()) {
        return;
    }

    let formData = new FormData(locationForm);
    let formObject = {};

    formData.forEach(function(value, key) {
        formObject[key] = value;
    });

    formObject.profileImageId = selectedImageId;
    formObject.imageGallery = JSON.stringify(selectedMultipleImageIds).slice(1, -1);

    $.ajax({
        url: locationForm.action,
        type: locationForm.method,
        contentType: "application/json",
        data: JSON.stringify(formObject),
        success: function(response) {
            console.log("Form submitted successfully:", response);
            $(locationModal).modal('hide');
            let newLocation = {
                latitude: parseFloat(formObject.latitude),
                longitude: parseFloat(formObject.longitude),
                title: formObject.title,
                shortDescription: formObject.shortDescription,
                idUrl: formObject.idUrl
            };
            putSingleMarkerOnMap(newLocation);
        },
        error: function(xhr, status, error) {
            console.error("Error submitting form:", error);
            if (xhr.status === 409) {
                alert("URL already exists. Please use a different URL.");
            } else {
                alert("Failed to save data. Please try again.");
            }
        }
    });
}

function validateForm() {
    let idUrl = locationForm.querySelector('#idUrl').value;
    let latitude = locationForm.querySelector('#latitude').value;
    let longitude = locationForm.querySelector('#longitude').value;

    if (!/^[a-z0-9_-]+$/.test(idUrl)) {
        alert("URL must contain only lowercase letters, numbers, '-' and '_' characters.");
        return false;
    }

    if (isNaN(latitude) || isNaN(longitude)) {
        alert("Latitude and Longitude must be numeric values.");
        return false;
    }

    return true;
}

function modeSwitchHandler() {
    if (document.getElementById('modeSwitch').value === 'enabled') {
        locationButton.removeEventListener('click', locationButtonNormalHandler);
        locationButton.textContent = "Dodaj Lokalizację";
        locationButton.addEventListener('click', openSaveLocationModal);
        clearAllPaths();
    }
    else {
        locationButton.removeEventListener('click', openSaveLocationModal);
        setLocationButtonToNormal();
    }
    if (!saveMarker) printTable("User Location", "Waiting for input", "Waiting for input", "");
}

function openSaveLocationModal() {
    fetchImageIds();
    $(locationModal).modal('show');
    document.getElementById('idUrl').value = transformInputToIdUrl(document.getElementById('tableTitle').value);
    document.getElementById('title').value = document.getElementById('tableTitle').value;
    document.getElementById('latitude').value = document.getElementById('lat').value;
    document.getElementById('longitude').value = document.getElementById('lng').value;
    document.getElementById('shortDescription').value = document.getElementById('shortDesc').value;
}

function fetchImageIds() {
    $.getJSON('/api/images/ids', function(data) {
        imageIds = data;
        currentPage = 0;
        handlePagination(); // Handle pagination first
        displayImages(); // Then display images
    });
}

function handlePagination() {
    // Adjust pagination buttons state based on current page and image count
    prevPageBtn.disabled = currentPage === 0;
    nextPageBtn.disabled = (currentPage + 1) * imagesPerPage >= imageIds.length;

}

function transformInputToIdUrl(inputValue) {
    let transformedValue = inputValue.toLowerCase().replace(/\s+/g, '-');
    return  transformedValue.replace(/[^a-z0-9-_]/g, '');
}

function setLocationButtonToNormal() {
    locationButton.textContent = "Prowadź mnie";
    locationButton.addEventListener('click', locationButtonNormalHandler);
}

function locationButtonNormalHandler() {
    if (markers.length > 0) {
        calculateShortestPath();
    }
}

function setModalButtons() {
    closeModalBtn.addEventListener("click", function() {
        $(locationModal).modal('hide');
    });

    profileImageSelection.addEventListener("click", function() {
        imagePickerContainer.style.display = 'flex';
        imageHandler();
        clearSelectedImages();
        ifMultipleImages = false;
    });

    imageGallerySelection.addEventListener("click", function() {
        imagePickerContainer.style.display = 'flex';
        imageHandler();
        clearSelectedImages();
        ifMultipleImages = true;
    });

    prevPageBtn.addEventListener("click", function() {
        if (currentPage > 0) {
            currentPage--;
            imageHandler();
        }
    });

    nextPageBtn.addEventListener("click", function() {
        if ((currentPage + 1) * imagesPerPage < imageIds.length) {
            currentPage++;
            imageHandler();
        }
    });

    imageElements = Array.from(document.querySelectorAll('.image-item'));
    imageElements.forEach(img => {
        img.addEventListener('click', function() {
            const clickedImageId = img.dataset.id;
            if(!ifMultipleImages) {
                if (clickedImageId === selectedImageId) {
                    selectedImageId = null;
                } else {
                    selectedImageId = clickedImageId;
                }
            }
            else {
                if (selectedMultipleImageIds.includes(clickedImageId)) {
                    removeSelectedImageFromGallery(clickedImageId);
                } else {
                    selectedMultipleImageIds.push(clickedImageId); // Select the clicked image
                }
            }
            updateImageSelection();
        });
    });

    // Handle Save button click
    document.getElementById('saveImageBtn').addEventListener('click', function() {
        saveSelectedImageId();
    });


    addImageBtn.addEventListener("click", addImageBtnHandler);

    document.getElementById('imageUploadInput').addEventListener('change', function(event) {
        const file = event.target.files[0];
        if (file) {
            uploadImage(file);
        }
    });
}

function clearSelectedImages() {
    document.querySelectorAll('.image-item').forEach(function(item) {
        item.classList.remove('selected');
    });
}

function updateImageSelection() {
    imageElements.forEach(img => {
        if (!ifMultipleImages) {
            if (img.dataset.id === selectedImageId) {
                img.classList.add('selected');
            } else {
                img.classList.remove('selected');
            }
        } else {
            if (selectedMultipleImageIds.includes(img.dataset.id)) {
                img.classList.add('selected');
            } else {
                img.classList.remove('selected');
            }
        }
    });
}


function addImageBtnHandler() {
    const file = imageUploadInput.files[0];
    if (!file) {
        alert('Please select an image to upload.');
        return;
    }
    const formData = new FormData();
    formData.append('file', file);

    fetch('/api/images/upload', {
        method: 'POST',
        body: formData,
    })
        .then(response => {
            if (!response.ok) {
                throw new Error('Failed to upload image');
            }
            return response.json();
        })
        .then(data => {
            alert('Image uploaded successfully!');
            // Fetch the updated list of image IDs and refresh the image picker
            fetchImageIds();
        })
        .catch(error => {
            console.error('Error uploading image:', error);
            alert('Error uploading image');
        });
}


function imageHandler() {
    displayImages();
    handlePagination();
}

function displayImages() {
    imageContainer.innerHTML = ''; // Clear existing content

    const start = currentPage * imagesPerPage;
    const end = Math.min(start + imagesPerPage, imageIds.length);
    const idsToDisplay = imageIds.slice(start, end);

    idsToDisplay.forEach(id => {
        fetchImage(id); // Fetch and display each image
    });

    // Update selection classes based on current selection state
    updateImageSelection();
}

function fetchImage(id) {
    let img = document.createElement('img');
    img.src = `/api/images/${id}`;
    img.className = 'image-item';
    img.dataset.id = id;

    img.addEventListener('click', function() {
        toggleImageSelection(id); // Toggle selection state using toggleImageSelection
    });

    // Check if this image was previously selected
    if (!ifMultipleImages && id === selectedImageId) {
        img.classList.add('selected');
    } else if (ifMultipleImages && selectedMultipleImageIds.includes(id)) {
        img.classList.add('selected');
    }

    // Add the image to the container
    imageContainer.appendChild(img);
}



function saveSelectedImageId() {
    updateImageSelection();


    clearSelectedImages();
    imagePickerContainer.style.display = 'none';
}

function toggleImageSelection(imageId) {
    const img = document.querySelector(`.image-item[data-id="${imageId}"]`);
    const isSelected = img.classList.contains('selected');

    if(!ifMultipleImages) {
        clearSelectedImages();

        // Toggle selection on clicked image
        if (!isSelected) {
            img.classList.add('selected');
            selectedImageId = imageId;
        } else {
            selectedImageId = null;
            img.classList.remove('selected');
        }
    }
    else {
        if (!isSelected) {
            img.classList.add('selected');
            selectedMultipleImageIds.push(imageId);
        } else {
            removeSelectedImageFromGallery(imageId);
            img.classList.remove('selected');
        }
    }
}

function removeSelectedImageFromGallery(imageId) {
    let index = selectedMultipleImageIds.indexOf(imageId);
    if (index !== -1) {
        selectedMultipleImageIds.splice(index, 1);
        updateImageSelection(); // Update UI after deselecting
    }
}




function calculateShortestPath() {
    let promises = markers.map(({ marker, location }) => {
        return new Promise((resolve, reject) => {
            const request = {
                origin: saveMarker.getPosition(),
                destination: marker.getPosition(),
                travelMode: google.maps.TravelMode.DRIVING
            };

            directionsService.route(request, (result, status) => {
                if (status === google.maps.DirectionsStatus.OK) {
                    const distance = result.routes[0].legs[0].distance.value;
                    resolve({ result, distance, location });
                } else {
                    reject(status);
                }
            });
        });
    });

    Promise.all(promises)
        .then(results => {
            let shortestDistance = Infinity;
            let shortestRoute = null;
            let shortestLocation = null;

            results.forEach(route => {
                if (route.distance < shortestDistance) {
                    shortestDistance = route.distance;
                    shortestRoute = route.result;
                    shortestLocation = route.location;
                }
            });

            if (shortestRoute && shortestLocation) {
                directionsRenderer.setDirections(shortestRoute);
                markerClickHandler(shortestLocation); // Trigger marker click handler with the shortest location data
            }
        })
        .catch(error => {
            console.error('Error calculating directions:', error);
        });
}

function clearAllPaths() {
    if (directionsRenderer) {
        directionsRenderer.setDirections({routes: []});
    }
}

