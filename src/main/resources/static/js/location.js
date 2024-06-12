let miniMap;

function initMiniMap(locationData) {
    const mapOptions = {
        center: { lat: locationData.latitude, lng: locationData.longitude },
        zoom: 17,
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

    miniMap = new google.maps.Map(document.getElementById('miniMap'), mapOptions);

    const marker = new google.maps.Marker({
        position: { lat: locationData.latitude, lng: locationData.longitude },
        map: miniMap,
        title: locationData.title
    });

    fetchProfileImage(locationData.idUrl);

    const imageGallery = document.getElementById('imageGallery');
    const imageIds = locationData.imageGallery.split(',');

    imageIds.forEach(id => {
        fetchImageById(id.trim())
            .then(imageUrl => {
                const imgElement = document.createElement('img');
                imgElement.src = imageUrl;
                imgElement.alt = 'Image ' + id;
                imgElement.classList.add('image-item');
                imageGallery.appendChild(imgElement);
            })
            .catch(error => {
                // Handle error fetching individual image
                console.error('Error fetching image ' + id + ':', error);
                // Optionally, display a placeholder or handle the error gracefully
            });
    });
}

function fetchProfileImage(idUrl) {
    fetch('/api/images/profile/' + idUrl)
        .then(response => {
            if (!response.ok) {
                if (response.status == 404) {
                    throw new Error('Profile image not found');
                } else {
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
            if (error.message === 'Profile image not found') {
                document.getElementById('profileImage').setAttribute('src', '');
                alert('Profile image not found');
            } else {
                console.error('Error fetching profile image:', error);
                alert('Error fetching profile image');
                document.getElementById('profileImage').setAttribute('src', '');
            }
        });
}

function fetchImageById(id) {
    return new Promise((resolve, reject) => {
        fetch('/api/images/' + id)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Failed to fetch image ' + id);
                }
                return response.blob();
            })
            .then(imageBlob => {
                const imageUrl = URL.createObjectURL(imageBlob);
                resolve(imageUrl);
            })
            .catch(error => {
                console.error('Error fetching image ' + id + ':', error);
                reject(error);
            });
    });
}

