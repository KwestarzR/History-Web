let button = null;

function initTest() {
    button = document.getElementById('testButton');
    button.addEventListener('click', onClick);
}

function onClick() {
    const jsonData = createJson();
    $.ajax({
        url: '/api/testSave',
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

function createJson() {
    const id = document.getElementById('id').value;
    const title = document.getElementById('title').value;
    const param = parseFloat(document.getElementById('param').value);
    if( isNaN(param) ) {
        return {
            id: id,
            title: "error",
            paramTest: 0
        };
    }
    else {
        return {
            id: id,
            title: title,
            paramTest: param
        };
    }
}