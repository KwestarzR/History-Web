// src/main/resources/static/js/map.js

function initMap() {

    var mapOptions = {
        center: { lat: 52.4064, lng: 16.9252 },
        zoom: 13,
        mapTypeId: 'roadmap',
        zoomControl: true,
        scaleControl: true
    };

    var map = new google.maps.Map(document.getElementById('map'), mapOptions);

    var locations = [
        { lat: 52.408266, lng: 16.933519, title: "Old Market Square" },
        { lat: 52.409538, lng: 16.931992, title: "Royal Castle" },
        { lat: 52.404438, lng: 16.947124, title: "Palm House" }
    ];

    locations.forEach(function(location) {
        new google.maps.Marker({
            position: { lat: location.lat, lng: location.lng },
            map: map,
            title: location.title
        });
    });
}
