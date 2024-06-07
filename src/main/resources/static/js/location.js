function initMap(location) {
    fetchProfileImage(location.idUrl);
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
        });
}