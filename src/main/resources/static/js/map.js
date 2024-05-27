let map;
let saveMarker = null;
let markers = [];
let saveButton = null;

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

    fetch('/api/locations')
        .then(response => response.json())
        .then(locations => {
            putMarkersOnMap(locations);
        })
        .catch(error => {
            console.error('Error fetching locations: ', error);
            alert('Error fetching locations');
        })


    document.getElementById('modeSwitch').addEventListener('change', modeSwitchHandler);
    saveButton = document.getElementById('saveButton');
}

function putMarkersOnMap(locations) {
    locations.forEach(function(location) {
        const marker = new google.maps.Marker({
            position: { lat: location.latitude, lng: location.longitude },
            map: map,
            title: location.title
        });

        marker.addListener('click', function() {
            markerClickHandler(location);
        });
        markers.push(marker);

    });
}

function modeSwitchHandler() {
    if (document.getElementById('modeSwitch').value === 'enabled') {
        enableSavingLocations();
    }
    else disableSavingLocations();
}

function enableSavingLocations() {
    map.addListener('click', mapClickerHandler);
    saveButton.addEventListener('click', saveLocation);
    if (saveMarker) {
        saveMarker.setMap(map);
        let location = saveMarker.getPosition();
        printTable("New Location", location.lat(), location.lng(), "Waiting for input");
    }
    else printTable("New Location", "Waiting for input", "Waiting for input", "Waiting for input");

    document.getElementById('lat').addEventListener('input', putSaveMarkerFromTextbox);
    document.getElementById('lng').addEventListener('input', putSaveMarkerFromTextbox);
}

function disableSavingLocations() {
    google.maps.event.clearListeners(map, 'click');
    saveButton.removeEventListener('click', saveLocation);
    if (saveMarker) saveMarker.setMap(null);

    document.getElementById('lat').removeEventListener('input', putSaveMarkerFromTextbox);
    document.getElementById('lng').removeEventListener('input', putSaveMarkerFromTextbox);
    printTable("N / A", "N / A", "N / A", "N / A");
}

function mapClickerHandler(event) {
    putSaveMarker(event.latLng);
}


function putSaveMarkerFromTextbox() {
    let lat = parseFloat(document.getElementById('lat').value);
    let lng = parseFloat(document.getElementById('lng').value);
    if (isNaN(lat) || isNaN(lng)) {
        console.log("Invalid coordinates");
    }
    else putSaveMarker(new google.maps.event.LatLng(lat, lng));
}

function putSaveMarker(location) {
    if (saveMarker) {
        saveMarker.setPosition(location);
    }
    else {
        saveMarker = new google.maps.Marker({
            position: location,
            map: map
        });
    }

    printTable("New Location", location.lat(), location.lng(), "Waiting for input");
}


function saveLocation() {
    if (saveMarker) {
        const location = saveMarker.getPosition();
        const jsonData = createJsonData(location);
        $.ajax({
            url: '/api/locations/save',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(jsonData),
            success: function (response) {
                alert('Location saved successfully!');
            },
            error: function (error) {
                console.error('Error:', error);
                alert("Error saving location");
            }
        });
    }
}

function createJsonData(location) {
    return {
        idUrl: "test",
        title: "Test title",
        latitude: location.lat(),
        longitude: location.lng(),
        shortDescription: null,
        fullDescription: null,
        profileImage: null,
        imageGallery: null
    };
}

function markerClickHandler(location) {
    printTable(location.title, location.latitude, location.longitude, location.shortDescription);
    fetchProfileImage(location.idUrl)
}

function printTable(title, lat, lng, shortDescription) {
    document.getElementById('title').value = title;
    document.getElementById('lat').value = lat;
    document.getElementById('lng').value = lng;
    document.getElementById('shortDesc').value = shortDescription;
}

function fetchProfileImage(idUrl) {
    fetch('/api/images/profile/' + idUrl)
        .then(response => {
            if(!response.ok) {
                if (response.status == 404) {
                    throw new Error('Profile image not found')
                }
                else {
                    throw new Error('Failed to fetch profile image');
                }
            }
            return response.blob();
        })
        .then(imageBlob => {
            const imageUrl = URL.createObjectURL(imageBlob);
            document.getElementById('profileImage').setAttribute('src', imageUrl);
        })
        .catch(error => {
            if (error.message === 'Profile image not found'){
                document.getElementById('profileImage').setAttribute('src', '');
                alert('Profile image not found');
            }
            else {
                console.error('Error fetching profile image:', error);
                alert('Error fetching profile image');
                document.getElementById('profileImage').setAttribute('src', '');
            }
        })
}
