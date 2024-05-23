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
        scaleControl: true
    };

    map = new google.maps.Map(document.getElementById('map'), mapOptions);

    putMarkersOnMap([
        { lat: 52.408266, lng: 16.933519, title: "Old Market Square" },
        { lat: 52.409538, lng: 16.931992, title: "Royal Castle" },
        { lat: 52.404438, lng: 16.947124, title: "Palm House" }
    ]);

    document.getElementById('modeSwitch').addEventListener('change', modeSwitchHandler);
    saveButton = document.getElementById('saveButton');
}

function putMarkersOnMap(locations) {
    locations.forEach(function(location) {
        const marker = new google.maps.Marker({
            position: { lat: location.lat, lng: location.lng },
            map: map,
            title: location.title
        });

        marker.addListener('click', function() {
            markerClickHandler(marker, location);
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
        printTable("New Location", location.lat(), location.lng());
    }
    else printTable("New Location", "Waiting for input", "Waiting for input");

    document.getElementById('lat').addEventListener('input', putSaveMarkerFromTextbox);
    document.getElementById('lng').addEventListener('input', putSaveMarkerFromTextbox);
}

function disableSavingLocations() {
    google.maps.event.clearListeners(map, 'click');
    saveButton.removeEventListener('click', saveLocation);
    if (saveMarker) saveMarker.setMap(null);

    document.getElementById('lat').removeEventListener('input', putSaveMarkerFromTextbox);
    document.getElementById('lng').removeEventListener('input', putSaveMarkerFromTextbox);
    printTable("N / A", "N / A", "N / A");
}

function mapClickerHandler(event) {
    putSaveMarker(event.latLng);
}


function putSaveMarkerFromTextbox(rawValue) {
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

    printTable("New Location", location.lat(), location.lng());
}


function saveLocation() {
    if (saveMarker) {
        const location = saveMarker.getPosition();
        const jsonData = createJsonData(location);
        $.ajax({
            url: '/locations/save',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({
                id_url: "test",
                title: "Test title",
                latitude: location.lat(),
                longitude: location.lng(),
                short_description: null,
                full_description: null,
                profileImage: null,
                imageGallery: null
            }),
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
        short_description: null,
        full_description: null,
        profileImage: null,
        imageGallery: null
    };
}

function markerClickHandler(marker, location) {
    printTable(location.title, location.lat, location.lng);
}

function printTable(title, lat, lng) {
    document.getElementById('title').value = title;
    document.getElementById('lat').value = lat
    document.getElementById('lng').value = lng;
}