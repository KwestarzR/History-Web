let map;
let markers = [];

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
}

function putMarkersOnMap(locations) {
    locations.forEach(function(location) {
        const marker = new google.maps.Marker({
            position: { lat: location.lat, lng: location.lng },
            map: map,
            title: location.title
        });

        // google.maps.event.addEventListener(marker, 'click', function() {
        //     markerClickHandler(marker, location);
        // })

        google.maps.event.addListener(marker, 'click', function() {
            markerClickHandler(marker, location);
        });

        markers.push(marker);


    });
}

function markerClickHandler(marker, location) {
    document.getElementById('lat').textContent = location.lat.toFixed(6);
    document.getElementById('lng').textContent = location.lng.toFixed(6);
    document.getElementById('title').textContent = location.title;
}
